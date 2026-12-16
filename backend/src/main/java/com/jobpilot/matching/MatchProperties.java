package com.jobpilot.matching;

/** Tunable matching settings. Bound from app.matching.* in application.yml (see MatchingConfig). */
public class MatchProperties {

    public static class Weights {
        private int requiredSkills = 40;
        private int preferredSkills = 10;
        private int roleRelevance = 15;
        private int experience = 10;
        private int education = 5;
        private int location = 10;
        private int workMode = 5;
        private int salary = 5;

        public int getRequiredSkills() { return requiredSkills; }
        public void setRequiredSkills(int v) { this.requiredSkills = v; }
        public int getPreferredSkills() { return preferredSkills; }
        public void setPreferredSkills(int v) { this.preferredSkills = v; }
        public int getRoleRelevance() { return roleRelevance; }
        public void setRoleRelevance(int v) { this.roleRelevance = v; }
        public int getExperience() { return experience; }
        public void setExperience(int v) { this.experience = v; }
        public int getEducation() { return education; }
        public void setEducation(int v) { this.education = v; }
        public int getLocation() { return location; }
        public void setLocation(int v) { this.location = v; }
        public int getWorkMode() { return workMode; }
        public void setWorkMode(int v) { this.workMode = v; }
        public int getSalary() { return salary; }
        public void setSalary(int v) { this.salary = v; }
    }

    private Weights weights = new Weights();
    private int notEligibleCap = 40;
    private int strongThreshold = 75;
    private int goodThreshold = 55;

    public Weights getWeights() { return weights; }
    public void setWeights(Weights weights) { this.weights = weights; }
    public int getNotEligibleCap() { return notEligibleCap; }
    public void setNotEligibleCap(int v) { this.notEligibleCap = v; }
    public int getStrongThreshold() { return strongThreshold; }
    public void setStrongThreshold(int v) { this.strongThreshold = v; }
    public int getGoodThreshold() { return goodThreshold; }
    public void setGoodThreshold(int v) { this.goodThreshold = v; }
}
