package edu.uopeople.capstone;

public enum Category {
    ACCOUNT_ACCESS("ACCOUNT_SUPPORT"), SOFTWARE("SOFTWARE_SUPPORT"),
    HARDWARE("HARDWARE_SUPPORT"), NETWORK("NETWORK_SUPPORT");

    private final String team;
    Category(String team) { this.team = team; }
    public String team() { return team; }
}
