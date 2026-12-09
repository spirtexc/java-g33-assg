/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package g33_assg;

/**
 *
 * @author user
 */
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Rating {
    private String ratingId;
    private String attendanceId;
    private int score;
    private String comment;
    private String ratingDate;
    
    public Rating(){
    }
    
    public String getRatingId() {
        return ratingId;
    }
    public void setRatingId(String ratingId) {
        this.ratingId = ratingId;
    }
    public String getAttendanceId() {
        return attendanceId;
    }
    public void setAttendanceId(String attendanceId) {
        this.attendanceId = attendanceId;
    }
    public int getScore() {
        return score;
    }
    public void setScore(int score) {
        this.score = score;
    }
    public String getComment() {
        return comment;
    }
    public void setComment(String comment) {
        this.comment = comment;
    }
    public String getRatingDate() {
        return ratingDate;
    }
    public void setRatingDate(String ratingDate) {
        this.ratingDate = ratingDate;
    }

    private static final String FilePath = "data/ratings.json";
    private static final ObjectMapper mapper =  new ObjectMapper().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    
    public static List<Rating> readAll() throws IOException{
        File file = new File(FilePath);
        if (!file.exists() || file.length() ==  0){
            return new ArrayList<>();
        }
        return mapper.readValue(file, new TypeReference<List<Rating>>(){});
    }
}
