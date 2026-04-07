package utils;

import com.github.javafaker.Faker;

public class RandomDataGenerator {
    private static Faker faker = new Faker();

    public static long getRandomId() {
        return faker.number().randomNumber(10, true);
    }

    public static String getRandomName() {
        return faker.name().firstName();
    }

    public static String getRandomUsername() {
        return faker.name().username();
    }

    public static String getRandomEmail() {
        return faker.internet().emailAddress();
    }

    public static String getRandomPassword() {
        return faker.internet().password();
    }
    
    public static String getRandomPhone() {
        return faker.phoneNumber().cellPhone();
    }
}
