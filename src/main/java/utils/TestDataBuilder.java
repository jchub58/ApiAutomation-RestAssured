package utils;

import models.*;
import java.util.Arrays;
import java.time.format.DateTimeFormatter;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

public class TestDataBuilder {

    public static Pet buildPetPayload() {
        long id = RandomDataGenerator.getRandomId();
        Category category = new Category(RandomDataGenerator.getRandomId(), "Dog");
        Tag tag = new Tag(RandomDataGenerator.getRandomId(), "Cute");
        
        return new Pet(
                id,
                category,
                RandomDataGenerator.getRandomName(),
                Arrays.asList("http://test-pet-image.com"),
                Arrays.asList(tag),
                "available"
        );
    }

    public static User buildUserPayload() {
        return new User(
                RandomDataGenerator.getRandomId(),
                RandomDataGenerator.getRandomUsername(),
                RandomDataGenerator.getRandomName(),
                RandomDataGenerator.getRandomName(),
                RandomDataGenerator.getRandomEmail(),
                RandomDataGenerator.getRandomPassword(),
                RandomDataGenerator.getRandomPhone(),
                1
        );
    }
    
    public static Order buildOrderPayload(long petId) {
        String timestamp = ZonedDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT);
        return new Order(
                RandomDataGenerator.getRandomId(),
                petId,
                1,
                timestamp,
                "placed",
                true
        );
    }
}
