/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package g33_assg;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 *
 * @author cwz
 */
public class Payment {

    private String paymentId;
    private String bookingId;
    private double amount;
    private String paymentDate;
    private String paymentStatus;

    public Payment() {}

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getPaymentDate() { return paymentDate; }
    public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    @JsonIgnore
    public boolean isPaid() {
        return "Paid".equalsIgnoreCase(paymentStatus);
    }
    
    private static final String paymentData = "data/payments.json";
    private static final ObjectMapper mapper = new ObjectMapper().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    public static List<Payment> load() throws IOException {
        File f = new File(paymentData);
        if (!f.exists() || f.length() == 0) {
            return new ArrayList<>();
        }
        return mapper.readValue(f, new TypeReference<List<Payment>>() {});
    }
    
    //For instructor
    public static void save(List<Payment> list) throws IOException {
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(paymentData), list);
    }
}
