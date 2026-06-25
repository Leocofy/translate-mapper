package com.felix.example;

import com.felix.example.dto.SourceAlarmDto;
import com.felix.example.dto.TargetAlarmDto;
import com.felix.example.dto.UserSourceDto;
import com.felix.example.dto.UserTargetDto;
import com.felix.example.mapper.AlarmMapper;
import com.felix.example.mapper.UserMapper;
import com.felix.translate.autoconfigure.MapperRegistry;
import com.felix.translate.core.annotation.FieldMapping;
import com.felix.translate.core.resolver.MappingResolver;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

interface MissingResolverMapper {
    @FieldMapping(resolverClass = MissingResolverMapper.NoDefaultCtorResolver.class)
    String toTarget(Object src);

    class NoDefaultCtorResolver implements MappingResolver<Object, String> {
        public NoDefaultCtorResolver(String x) {}
        @Override public String resolve(Object source) { return null; }
    }
}

@SpringBootTest
class TranslateMapperTests {

    static ConfigurableApplicationContext ctx;
    static MapperRegistry registry;

    @BeforeAll
    static void setup() {
        ctx = new SpringApplicationBuilder(ExampleApplication.class).profiles("demo").run();
        registry = ctx.getBean(MapperRegistry.class);
    }

    // ------------------------------------------------------------------
    // Nested 1: 纯字段风格（Mapper 接口零注解，所有规则写在 Target 字段上）
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("Alarm: 字段风格 Mapper")
    class AlarmFieldStyleTests {

        final AlarmMapper mapper = registry.getMapper(AlarmMapper.class);

        @Test
        @DisplayName("alarmStatus=true 且 alarmMsg=火警 → eventType=FIRE")
        void fireAlarm_mapsToFire() {
            SourceAlarmDto src = SourceAlarmDto.builder()
                    .alarmStatus(true).alarmMsg("火警").deviceId("DEV-001").build();
            TargetAlarmDto tgt = mapper.toTarget(src);

            assertAll("fire alarm",
                    () -> assertEquals("FIRE", tgt.getEventType()),
                    () -> assertEquals("DEV-001", tgt.getDeviceCode()));
        }

        @Test
        @DisplayName("alarmStatus=true 但 alarmMsg!=火警 → eventType=NORMAL")
        void smokeAlarm_mapsToNormal() {
            SourceAlarmDto src = SourceAlarmDto.builder()
                    .alarmStatus(true).alarmMsg("烟雾").deviceId("DEV-002").build();
            TargetAlarmDto tgt = mapper.toTarget(src);

            assertAll("smoke alarm",
                    () -> assertEquals("NORMAL", tgt.getEventType()),
                    () -> assertEquals("DEV-002", tgt.getDeviceCode()));
        }

        @Test
        @DisplayName("alarmStatus=false → eventType=NORMAL")
        void disabledAlarm_mapsToNormal() {
            SourceAlarmDto src = SourceAlarmDto.builder()
                    .alarmStatus(false).alarmMsg("正常").deviceId("DEV-003").build();
            TargetAlarmDto tgt = mapper.toTarget(src);

            assertAll("normal alarm",
                    () -> assertEquals("NORMAL", tgt.getEventType()),
                    () -> assertEquals("DEV-003", tgt.getDeviceCode()));
        }

        @Test
        @DisplayName("source=null → 返回一个各字段为 null 的 Target 实例（已填默认值的除外）")
        void nullSource_returnsBlankTarget() {
            TargetAlarmDto tgt = mapper.toTarget(null);
            assertNotNull(tgt);
            assertNull(tgt.getEventType());
            assertNull(tgt.getDeviceCode());
        }
    }

    // ------------------------------------------------------------------
    // Nested 2: 混合风格（Mapper 方法上少量字段 + Target 字段上主规则）
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("User: 混合风格 Mapper")
    class UserMixedStyleTests {

        final UserMapper mapper = registry.getMapper(UserMapper.class);

        @Test
        @DisplayName("VIP 白金用户 → 完整映射包括 resolverBeanName=vipLevelResolverBean")
        void platinumUser_fullMapping() {
            UserSourceDto src = UserSourceDto.builder()
                    .firstName("李").lastName("明")
                    .age(32).phone("13812345678").province("浙江省")
                    .birthDate(LocalDate.of(1993, 5, 15))
                    .genderCode("M").vip(true).balance(25680.50).build();

            UserTargetDto tgt = mapper.toTarget(src);

            assertAll("platinum",
                    () -> assertEquals("李 明", tgt.getFullName()),
                    () -> assertEquals("ADULT", tgt.getAgeGroup()),
                    () -> assertEquals(Integer.valueOf(32), tgt.getAge()),
                    () -> assertEquals("138****5678", tgt.getMaskedPhone()),
                    () -> assertEquals("浙江省", tgt.getRegionLabel()),
                    () -> assertEquals("男性", tgt.getGenderText()),
                    () -> assertEquals("PLATINUM", tgt.getVipLevel()),
                    () -> assertEquals("¥25680.50", tgt.getBalanceDisplay()));
        }

        @Test
        @DisplayName("VIP 金/银根据余额区分")
        void goldUser_resolverBeanName_works() {
            UserSourceDto gold = UserSourceDto.builder()
                    .firstName("张").lastName("三").age(28).phone("13500001111")
                    .province("北京市").genderCode("M").vip(true).balance(5000.0).build();
            UserSourceDto silver = UserSourceDto.builder()
                    .firstName("王").lastName("四").age(25).phone("13500002222")
                    .province("上海市").genderCode("F").vip(true).balance(500.0).build();

            UserTargetDto g = mapper.toTarget(gold);
            UserTargetDto s = mapper.toTarget(silver);

            assertAll("gold vs silver",
                    () -> assertEquals("GOLD", g.getVipLevel()),
                    () -> assertEquals("SILVER", s.getVipLevel()));
        }

        @Test
        @DisplayName("非 VIP 用户 → vipLevel=NONE")
        void nonVipUser_levelNone() {
            UserSourceDto src = UserSourceDto.builder()
                    .firstName("陈").lastName("五").age(40).phone("13500003333")
                    .province("广东省").genderCode("F").vip(false).balance(0.0).build();

            UserTargetDto tgt = mapper.toTarget(src);

            assertAll("non-vip",
                    () -> assertEquals("陈 五", tgt.getFullName()),
                    () -> assertEquals("ADULT", tgt.getAgeGroup()),
                    () -> assertEquals("女性", tgt.getGenderText()),
                    () -> assertEquals("NONE", tgt.getVipLevel()),
                    () -> assertEquals("¥0.00", tgt.getBalanceDisplay()));
        }
    }

    // ------------------------------------------------------------------
    // Nested 3: 自动默认值（Resolver 或字段拷贝返回 null 时走 defaultValue）
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("User: defaultValue 自动填充")
    class UserDefaultValueTests {

        final UserMapper mapper = registry.getMapper(UserMapper.class);

        @Test
        @DisplayName("源字段全为 null → 全部 defaultValue 生效（含类型转换）")
        void allNullSource_defaultsApplied() {
            UserSourceDto src = UserSourceDto.builder()
                    .firstName(null).lastName(null)
                    .age(null).phone(null).province(null)
                    .birthDate(null).genderCode(null).vip(null).balance(null).build();

            UserTargetDto tgt = mapper.toTarget(src);

            assertAll("defaults",
                    () -> assertEquals("匿名", tgt.getFullName()),
                    () -> assertEquals("UNKNOWN", tgt.getAgeGroup()),
                    () -> assertEquals(Integer.valueOf(0), tgt.getAge()),
                    () -> assertEquals("********", tgt.getMaskedPhone()),
                    () -> assertEquals("未知地区", tgt.getRegionLabel()),
                    () -> assertEquals("未指定", tgt.getGenderText()),
                    () -> assertEquals("NONE", tgt.getVipLevel()),
                    () -> assertEquals("¥0.00", tgt.getBalanceDisplay()));
        }

        @Test
        @DisplayName("部分字段为 null → 仅缺失字段走默认值")
        void partialNull_mixedDefaults() {
            UserSourceDto src = UserSourceDto.builder()
                    .firstName("小").lastName("花")           // fullName 有值
                    .age(null)                                 // age 缺省 → 0
                    .phone(null)                               // maskedPhone 缺省
                    .province("四川省")                        // regionLabel 有值
                    .genderCode("F").vip(false).balance(100.0)
                    .build();

            UserTargetDto tgt = mapper.toTarget(src);

            assertAll("partial",
                    () -> assertEquals("小 花", tgt.getFullName()),
                    () -> assertEquals("UNKNOWN", tgt.getAgeGroup()),
                    () -> assertEquals(Integer.valueOf(0), tgt.getAge()),
                    () -> assertEquals("********", tgt.getMaskedPhone()),
                    () -> assertEquals("四川省", tgt.getRegionLabel()),
                    () -> assertEquals("女性", tgt.getGenderText()),
                    () -> assertEquals("NONE", tgt.getVipLevel()));
        }
    }

    // ------------------------------------------------------------------
    // Nested 4: 异常路径（找不到 Resolver、字段写失败）
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("异常路径：找不到 Resolver Bean")
    class ExceptionTests {

        @Test
        @DisplayName("resolverClass 指定了一个无法实例化的 Bean → invoke 时抛 MappingException")
        void missingResolver_throwsMappingException() {
            MissingResolverMapper mapper = registry.getMapper(MissingResolverMapper.class);
            assertThrows(com.felix.translate.core.exception.MappingException.class,
                    () -> mapper.toTarget(new Object()));
        }
    }
}
