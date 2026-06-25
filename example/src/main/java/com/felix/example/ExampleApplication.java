package com.felix.example;

import com.felix.example.dto.SourceAlarmDto;
import com.felix.example.dto.TargetAlarmDto;
import com.felix.example.dto.UserSourceDto;
import com.felix.example.dto.UserTargetDto;
import com.felix.example.mapper.AlarmMapper;
import com.felix.example.mapper.UserMapper;
import com.felix.translate.autoconfigure.MapperRegistry;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class ExampleApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext ctx = new SpringApplicationBuilder(ExampleApplication.class)
                .profiles("demo")
                .run(args);

        MapperRegistry registry = ctx.getBean(MapperRegistry.class);

        runAlarmDemo(registry);
        runUserDemo(registry);
        runDefaultValueDemo(registry);

        System.out.println("\n==== ALL EXAMPLES PASSED ====\n");
    }

    private static void runAlarmDemo(MapperRegistry registry) {
        System.out.println("\n--- Demo 1: Alarm field-style mapping ---");
        AlarmMapper mapper = registry.getMapper(AlarmMapper.class);

        SourceAlarmDto fireAlarm = SourceAlarmDto.builder().alarmStatus(true).alarmMsg("火警").deviceId("DEV-001").build();
        SourceAlarmDto smokeAlarm = SourceAlarmDto.builder().alarmStatus(true).alarmMsg("烟雾").deviceId("DEV-002").build();
        SourceAlarmDto normalAlarm = SourceAlarmDto.builder().alarmStatus(false).alarmMsg("正常").deviceId("DEV-003").build();

        TargetAlarmDto fire = mapper.toTarget(fireAlarm);
        TargetAlarmDto smoke = mapper.toTarget(smokeAlarm);
        TargetAlarmDto normal = mapper.toTarget(normalAlarm);

        print("fire  -> " + fire);
        print("smoke -> " + smoke);
        print("normal-> " + normal);

        assertEq("FIRE", fire.getEventType(), "fire.eventType");
        assertEq("DEV-001", fire.getDeviceCode(), "fire.deviceCode");
        assertEq("NORMAL", smoke.getEventType(), "smoke.eventType");
        assertEq("NORMAL", normal.getEventType(), "normal.eventType");
    }

    private static void runUserDemo(MapperRegistry registry) {
        System.out.println("\n--- Demo 2: User mixed-style mapping ---");
        UserMapper mapper = registry.getMapper(UserMapper.class);

        UserSourceDto platinumUser = UserSourceDto.builder()
                .firstName("李").lastName("明")
                .age(32).phone("13812345678").province("浙江省")
                .genderCode("M").vip(true).balance(25680.50).build();

        UserSourceDto minor = UserSourceDto.builder()
                .firstName("小").lastName("花")
                .age(14).phone("13099998888").province("四川省")
                .genderCode("F").vip(false).balance(0.0).build();

        UserTargetDto t1 = mapper.toTarget(platinumUser);
        UserTargetDto t2 = mapper.toTarget(minor);

        print("platinum -> " + t1);
        print("minor    -> " + t2);

        assertEq("李 明", t1.getFullName(), "platinum.fullName");
        assertEq("ADULT", t1.getAgeGroup(), "platinum.ageGroup");
        assertEq(32, t1.getAge(), "platinum.age");
        assertEq("138****5678", t1.getMaskedPhone(), "platinum.maskedPhone");
        assertEq("浙江省", t1.getRegionLabel(), "platinum.regionLabel");
        assertEq("男性", t1.getGenderText(), "platinum.genderText");
        assertEq("PLATINUM", t1.getVipLevel(), "platinum.vipLevel");
        assertEq("¥25680.50", t1.getBalanceDisplay(), "platinum.balanceDisplay");

        assertEq("小 花", t2.getFullName(), "minor.fullName");
        assertEq("MINOR", t2.getAgeGroup(), "minor.ageGroup");
        assertEq(14, t2.getAge(), "minor.age");
        assertEq("女性", t2.getGenderText(), "minor.genderText");
        assertEq("NONE", t2.getVipLevel(), "minor.vipLevel");
        assertEq("¥0.00", t2.getBalanceDisplay(), "minor.balanceDisplay");
    }

    private static void runDefaultValueDemo(MapperRegistry registry) {
        System.out.println("\n--- Demo 3: defaultValue when source is null ---");
        UserMapper mapper = registry.getMapper(UserMapper.class);

        UserSourceDto allNull = UserSourceDto.builder()
                .firstName(null).lastName(null)
                .age(null).phone(null).province(null)
                .genderCode(null).vip(null).balance(null).build();

        UserTargetDto t = mapper.toTarget(allNull);

        print("allNull -> " + t);

        assertEq("匿名", t.getFullName(), "default.fullName");
        assertEq("UNKNOWN", t.getAgeGroup(), "default.ageGroup");
        assertEq(0, t.getAge(), "default.age");
        assertEq("********", t.getMaskedPhone(), "default.maskedPhone");
        assertEq("未知地区", t.getRegionLabel(), "default.regionLabel");
        assertEq("未指定", t.getGenderText(), "default.genderText");
        assertEq("NONE", t.getVipLevel(), "default.vipLevel");
        assertEq("¥0.00", t.getBalanceDisplay(), "default.balanceDisplay");
    }

    private static void assertEq(Object expected, Object actual, String field) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("[" + field + "] expected=" + expected + " actual=" + actual);
        }
    }

    private static void print(String s) { System.out.println(s); }
}
