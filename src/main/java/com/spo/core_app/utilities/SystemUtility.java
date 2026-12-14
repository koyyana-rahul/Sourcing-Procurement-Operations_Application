package com.spo.core_app.utilities;

import com.spo.core_app.models.GlobalRecord;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Random;

import static org.hibernate.annotations.UuidGenerator.Style.RANDOM;

@Service
public class SystemUtility {
    // since we set this for all the classes we create and get from the user
    // we have kept setGlobalRecordFields as a utilityFunc

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
   // private static final Random random = new Random();
    private static final SecureRandom RANDOM = new SecureRandom();

    public static void setGlobalRecordProperties(GlobalRecord globalRecord,
                                                 LocalDateTime createdAt,
                                                 LocalDateTime updatedAt,
                                                 String createdBy,
                                                 String updatedBy){
      //  GlobalRecord.builder().createdAt(createdAt).updatedAt(updatedAt).createdBy(createdBy).updatedBy(updatedBy).build();
        globalRecord.setCreatedAt(createdAt);
        globalRecord.setUpdatedAt(updatedAt);
        globalRecord.setCreatedBy(createdBy);
        globalRecord.setUpdatedBy(updatedBy);

    }

    //generates values for all entity class IDS as COMPANY-001, ATTACHMENT-00
    public static String generate(String prefix){
        if (prefix == null || prefix.isBlank()) {
            throw new IllegalArgumentException("Prefix cannot be null or empty");
        }

        int randomNumber = 100 + RANDOM.nextInt(900);
        // Generates 100 -> 999

        return prefix.toUpperCase()
                .replaceAll("\\s+", "_")
                + "-"
                + randomNumber;
    }


    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "@#$%&*!";
    private static final String COMBINATIONCHARACTERS =
            UPPERCASE + LOWERCASE + DIGITS + SPECIAL;


    public static String generateTemporaryPassword() {

        int passwordLength = 12;
        StringBuilder password = new StringBuilder();

        // Ensure at least one character from each category
        password.append(UPPERCASE.charAt(RANDOM.nextInt(UPPERCASE.length())));
        password.append(LOWERCASE.charAt(RANDOM.nextInt(LOWERCASE.length())));
        password.append(DIGITS.charAt(RANDOM.nextInt(DIGITS.length())));
        password.append(SPECIAL.charAt(RANDOM.nextInt(SPECIAL.length())));

        // Fill remaining characters randomly
        for (int i = 4; i < passwordLength; i++) {
            password.append(
                    CHARACTERS.charAt(
                            RANDOM.nextInt(CHARACTERS.length())
                    )
            );
        }

        // Shuffle characters
        char[] chars = password.toString().toCharArray();

        for (int i = chars.length - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);

            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }

        return new String(chars);
    }



}
