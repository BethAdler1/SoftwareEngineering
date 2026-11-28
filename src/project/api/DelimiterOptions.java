package project.api;
//Custom delimiter config type
public class DelimiterOptions {
    private char delimiter;
    private boolean isDefault;

    public DelimiterOptions(char delimiter, boolean isDefault) {
        this.delimiter = delimiter;
        this.isDefault = isDefault;
    }

    //returns the delimiter character
    public char getDelimiter() {
        delimiter = isDefault ? ',' : delimiter;
        return delimiter;
    }

    // checks if the the default shold be used instead of custom
    public boolean isDefault() {
        isDefault = isDefault ? true : isDefault;
        return isDefault;
    }
}
