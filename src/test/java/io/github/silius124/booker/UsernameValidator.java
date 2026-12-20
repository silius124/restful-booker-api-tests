package io.github.silius124.booker;

public class UsernameValidator {
    private final static int MIN_LENGTH = 3;
    private final static int MAX_LENGTH = 20;

    public boolean isValid(String username){
        if(username == null){
            return false;
        }

        return username.length() >= MIN_LENGTH && username.length() <= MAX_LENGTH;
    }
}
