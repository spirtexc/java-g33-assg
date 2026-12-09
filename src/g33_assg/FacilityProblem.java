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
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FacilityProblem {
    private String issueId;
    private String reportedByInstructorId;
    private String facilityArea;
    private String issueDescription;
    private String reportedDate;
    private String issueStatus;
    private String officerRemarks;
    
    public FacilityProblem(){
    }
    public FacilityProblem(String issueId, 
                           String reportedByInstructorId, 
                           String facilityArea, 
                           String issueDescription, 
                           String reportedDate, 
                           String issueStatus, 
                           String officerRemarks){
        this.issueId = issueId;
        this.reportedByInstructorId = reportedByInstructorId;
        this.facilityArea = facilityArea;
        this.issueDescription = issueDescription;
        this.reportedDate = reportedDate;
        this.issueStatus = issueStatus;
        this.officerRemarks = officerRemarks;
    }
    
    public boolean canEdit(){
        return "Reported".equals(issueStatus);
    }
    
    public String getIssueId(){
        return issueId; 
    }
    public void setIssueId(String issueId){
        this.issueId = issueId;
    }
    public String getReportedByInstructorId() {
        return reportedByInstructorId;
    }
    public void setReportedByInstructorId(String reportedByInstructorId) {
        this.reportedByInstructorId = reportedByInstructorId;
    }
    public String getFacilityArea() {
        return facilityArea;
    }
    public void setFacilityArea(String facilityArea) {
        this.facilityArea = facilityArea;
    }
    public String getIssueDescription() {
        return issueDescription;
    }
    public void setIssueDescription(String issueDescription) {
        this.issueDescription = issueDescription;
    }
    public String getReportedDate() {
        return reportedDate;
    }
    public void setReportedDate(String reportedDate) {
        this.reportedDate = reportedDate;
    }
    public String getIssueStatus() {
        return issueStatus;
    }
    public void setIssueStatus(String issueStatus) {
        this.issueStatus = issueStatus;
    }
    public String getOfficerRemarks() {
        return officerRemarks;
    }
    public void setOfficerRemarks(String officerRemarks) {
        this.officerRemarks = officerRemarks;
    }
    
    @Override
    public String toString() {
        return issueId + " | " + facilityArea + " | " + issueStatus + " | " + reportedDate;
    }
    
    private static final String FilePath = "data/facility_problem.json";
    
    private static final ObjectMapper mapper = new ObjectMapper()
        .enable(SerializationFeature.INDENT_OUTPUT)
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    
    public static List<FacilityProblem> readAll() throws IOException{
        File file = new File(FilePath);
        if (!file.exists() || file.length() == 0){
            return new ArrayList<>();
        }
        return mapper.readValue(file, new TypeReference<List<FacilityProblem>>(){});
    }
    
    public static void saveAll(List<FacilityProblem> list) throws IOException{
        File file = new File(FilePath);
        if (file.getParentFile() != null){
            file.getParentFile().mkdirs();
        }
        mapper.writeValue(file, list);
    }
        
    public static List<FacilityProblem> searchKeyword(String keyword) throws IOException{
        String key = keyword.toLowerCase();
        List<FacilityProblem> result = new ArrayList<>();
        
        for (FacilityProblem p : readAll()){
            if (p.getIssueId().toLowerCase().contains(key)
                || p.getFacilityArea().toLowerCase().contains(key)
                || p.getIssueDescription().toLowerCase().contains(key)
                || p.getIssueStatus().toLowerCase().contains(key)){
                
                result.add(p);
            }
        }
        return result;
    }
    
    public static FacilityProblem findIssueId(List<FacilityProblem> list, String issueId){
        for (FacilityProblem p : list){
            if (p.getIssueId().equals(issueId)){
                return p;
            }
        }
        return null;
    }
    
    public static String generateId(List<FacilityProblem> list){
        int max = 0;
        for(FacilityProblem p : list){
            int number = Integer.parseInt(p.getIssueId().substring(3));
            if (number > max){
                max = number;
            }
        }
        return String.format("FPR%03d", max + 1);
    }
}    

