package com.finexcore.fcls.usc;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EmailMatcher {
    public static void main(String[] args) {
        matchEmail();
        matchFax();
    }

    private static void matchFax() {
        String faxIds = "Borrower_Usd, test (123456789)^ Borrower_Usd (mine) (123456789)";
        String[] faxArray = faxIds.split("\\^");
        ArrayList<String> faxes = new ArrayList<>();

        for (String faxRecipient : faxArray) {
            System.out.println("FAX from DB : " + faxRecipient);

            faxRecipient = faxRecipient.trim();

            int lastParIndex = faxRecipient.lastIndexOf("(");
            if (lastParIndex == -1) {
                System.out.println("No parenthesis '(' in fax recipient: " + faxRecipient);
                continue;
            }
            String faxNumber = faxRecipient.substring(lastParIndex + 1, faxRecipient.length() - 1);
            String faxName = faxRecipient.substring(0, lastParIndex).trim();
            faxes.add(faxName + " : "+ faxNumber);
        }
        System.out.println("Found faxes: " + faxes);
    }

        private static void matchEmail () {
            String input = "Valid emails: (email1@example.com)^ (email2@domain.org)^ and (invalid-email)";

            // Define the regex pattern
            String regex = "\\(([a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})\\)";
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(input);

            // Collect matched emails
            ArrayList<String> emails = new ArrayList<>();
            while (matcher.find()) {
                // Group 1 contains the email inside the parentheses
                emails.add(matcher.group(1));
            }

            // Output the results
            if (!emails.isEmpty()) {
                System.out.println("Found emails: " + emails);
            } else {
                System.out.println("No valid emails found.");
            }
        }
    }
