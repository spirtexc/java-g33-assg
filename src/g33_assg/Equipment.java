package g33_assg;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author dacon
 */
public class Equipment {

    private static final String SOURCE_PATH = "data/equipment.json";
    private static final ObjectMapper JACKSON = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    private String unitId;
    private String equipmentId;
    private String equipmentName;
    private String unitCondition;
    private String availabilityStatus;

    public Equipment() {
    }

    public Equipment(String unitId, String equipmentId, String equipmentName, String unitCondition, String availabilityStatus) {
        this.unitId = unitId;
        this.equipmentId = equipmentId;
        this.equipmentName = equipmentName;
        this.unitCondition = unitCondition;
        this.availabilityStatus = availabilityStatus;
    }

    public static List<Equipment> fetchAll() throws IOException {
        File source = new File(SOURCE_PATH);
        if (!source.exists() || source.length() == 0) {
            return new ArrayList<>();
        }
        return JACKSON.readValue(source, new TypeReference<List<Equipment>>() {});
    }

    public static void persist(List<Equipment> units) throws IOException {
        File target = new File(SOURCE_PATH);
        if (target.getParentFile() != null) {
            target.getParentFile().mkdirs();
        }
        JACKSON.writeValue(target, units);
    }

    public static Equipment lookupUnit(List<Equipment> units, String code) {
        for (Equipment item : units) {
            if (item.unitId != null && item.unitId.equals(code)) {
                return item;
            }
        }
        return null;
    }

    public static Equipment lookupName(List<Equipment> units, String name) {
        for (Equipment item : units) {
            if (item.equipmentName != null && item.equipmentName.equalsIgnoreCase(name)) {
                return item;
            }
        }
        return null;
    }

    public static String issueEquipmentCode(List<Equipment> units) {
        int highest = 0;
        for (Equipment item : units) {
            highest = Math.max(highest, numberPart(item.equipmentId));
        }
        return String.format("EQP%03d", highest + 1);
    }

    public static String issueUnitCode(List<Equipment> units, String code) {
        int highest = 0;
        for (Equipment item : units) {
            if (code.equals(item.equipmentId) && item.unitId != null) {
                String tail = item.unitId.substring(item.unitId.lastIndexOf('U') + 1);
                highest = Math.max(highest, numberPart(tail));
            }
        }
        return String.format("%s-U%02d", code, highest + 1);
    }

    public static List<String> distinctCodes(List<Equipment> units) {
        List<String> codes = new ArrayList<>();
        for (Equipment item : units) {
            if (item.equipmentId != null && !codes.contains(item.equipmentId)) {
                codes.add(item.equipmentId);
            }
        }
        codes.sort(null);
        return codes;
    }

    public static int tally(List<Equipment> units, String code, String status, String condition) {
        int total = 0;
        for (Equipment item : units) {
            boolean sameCode = code.equals(item.equipmentId);
            boolean statusOk = status == null || status.equals(item.availabilityStatus);
            boolean conditionOk = condition == null || condition.equals(item.unitCondition);
            if (sameCode && statusOk && conditionOk) {
                total++;
            }
        }
        return total;
    }

    private static int numberPart(String text) {
        try {
            return Integer.parseInt(text.replaceAll("\\D", ""));
        } catch (RuntimeException ex) {
            return 0;
        }
    }

    public boolean containsText(String keyword) {
        String needle = keyword == null ? "" : keyword.trim().toLowerCase();
        String haystack = (unitId + " " + equipmentId + " " + equipmentName + " " + unitCondition + " " + availabilityStatus).toLowerCase();
        return haystack.contains(needle);
    }

    public boolean busy() {
        return "In Use".equals(availabilityStatus);
    }

    public String getUnitId() { return unitId; }
    public void setUnitId(String unitId) { this.unitId = unitId; }

    public String getEquipmentId() { return equipmentId; }
    public void setEquipmentId(String equipmentId) { this.equipmentId = equipmentId; }

    public String getEquipmentName() { return equipmentName; }
    public void setEquipmentName(String equipmentName) { this.equipmentName = equipmentName; }

    public String getUnitCondition() { return unitCondition; }
    public void setUnitCondition(String unitCondition) { this.unitCondition = unitCondition; }

    public String getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(String availabilityStatus) { this.availabilityStatus = availabilityStatus; }

    @Override
    public String toString() {
        return unitId + " - " + equipmentName + " (" + unitCondition + ", " + availabilityStatus + ")";
    }
}
