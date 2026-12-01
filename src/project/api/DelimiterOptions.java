package project.api;
//Custom delimiter config type
public class DelimiterOptions {
    private final char pairDelimiter;
    private final char resultDelimiter;
    private final boolean isDefault;

    public DelimiterOptions(char pairDelimiter, char resultDelimiter, boolean isDefault) {
        this.pairDelimiter = pairDelimiter;
        this.resultDelimiter = resultDelimiter;
        this.isDefault = isDefault;
    }

    //returns the pair delimiter character
    public char getPairDelimiter() {
        return pairDelimiter;
    }

    //returns the result delimiter character
    public char getResultDelimiter() {
        return resultDelimiter;
    }

    // checks if the the default shold be used instead of custom
    public boolean isDefault() {
        return isDefault;
    }
}
