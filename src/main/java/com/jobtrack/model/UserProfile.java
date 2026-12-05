
package com.jobtrack.model;

public class UserProfile {

    private String fullName;
    private String professionalTitle;
    private String username;
    private String email;
    private String phone;
    private String profilePicturePath;
    private String bio;
    private String githubUrl;
    private String linkedinUrl;
    private String portfolioUrl;

    public UserProfile() {
    }

    public UserProfile(
            String fullName,
            String professionalTitle,
            String username,
            String email,
            String phone,
            String profilePicturePath,
            String bio,
            String githubUrl,
            String linkedinUrl,
            String portfolioUrl
    ) {
        this.fullName = fullName;
        this.professionalTitle = professionalTitle;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.profilePicturePath = profilePicturePath;
        this.bio = bio;
        this.githubUrl = githubUrl;
        this.linkedinUrl = linkedinUrl;
        this.portfolioUrl = portfolioUrl;
    }

    public String getFullName() {
        return fullName;
    }

    public String getDisplayName() {
        if (fullName != null && !fullName.isBlank()) {
            return fullName.trim();
        }
        if (username != null && !username.isBlank()) {
            return username.trim();
        }
        return "User";
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getProfessionalTitle() {
        return professionalTitle;
    }

    public void setProfessionalTitle(String professionalTitle) {
        this.professionalTitle = professionalTitle;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getProfilePicturePath() {
        return profilePicturePath;
    }

    public void setProfilePicturePath(String profilePicturePath) {
        this.profilePicturePath = profilePicturePath;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    public String getPortfolioUrl() {
        return portfolioUrl;
    }

    public void setPortfolioUrl(String portfolioUrl) {
        this.portfolioUrl = portfolioUrl;
    }
}
