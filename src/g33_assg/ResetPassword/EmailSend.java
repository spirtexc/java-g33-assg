/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package g33_assg.ResetPassword;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.security.SecureRandom;
import java.util.Properties;

/**
 *
 * @author cwz
 */
public class EmailSend {

    
    //https://cli.nylas.com/guides/send-email-java to know how this code works
    public static void sendNewPassword(String fromRole, String toEmail, String fullName, String newPassword ,String action) throws Exception {
        String from = Env.require("GMAIL_USER");
        String appPassword = Env.require("GMAIL_APP_PASSWORD");

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(from, appPassword);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(from, "SDAMS"));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
        if (action.equals("reset")){
        message.setSubject("SDAMS password reset");
        message.setText("Hi " + fullName + ",\n\n"
                + "Your SDAMS password has been reset by " + fromRole + ".\n" 
                + "Your new password is: " + newPassword + "\n\n"
                + "Please keep it private.\n");
        }else if (action.equals("create")){
            message.setSubject("SDAMS account created");
                message.setText("Hi " + fullName + ",\n\n"
                + "Your SDAMS account has been created by " + fromRole + ".\n" 
                + "Your password is: " + newPassword + "\n\n"
                + "Please keep it private.\n");
        } else {
            throw new IllegalArgumentException("Unknown email action: " + action);
        }
        Transport.send(message);
    }
    public static String generatePassword() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
