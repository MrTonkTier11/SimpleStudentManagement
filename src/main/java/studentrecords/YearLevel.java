package studentrecords;

public enum YearLevel {
    FIRST_YEAR(1, "1st Year"),
    SECOND_YEAR(2, "2nd Year"),
    THIRD_YEAR(3, "3rd Year"),
    FOURTH_YEAR(4, "4th Year");

    private final int value;
    private final String label;

    YearLevel(int value, String label) {
        this.value = value;
        this.label = label;
    }

    public int getValue() {
        return value;
    }

    public static YearLevel fromDatabaseValue(String value) {
        if (value == null) {
            return null;
        }

        String normalized = value.trim();
        for (YearLevel yearLevel : values()) {
            if (String.valueOf(yearLevel.value).equals(normalized)
                    || yearLevel.label.equals(normalized)
                    || yearLevel.name().equals(normalized)) {
                return yearLevel;
            }
        }

        return null;
    }

    public static String displayValue(String value) {
        YearLevel yearLevel = fromDatabaseValue(value);
        return yearLevel == null ? value : yearLevel.toString();
    }

    @Override
    public String toString() {
        return label;
    }
}
