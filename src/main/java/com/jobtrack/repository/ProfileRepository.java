
package com.jobtrack.repository;

import com.jobtrack.database.DatabaseConnection;
import com.jobtrack.model.UserProfile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ProfileRepository {

    public Optional<UserProfile> findProfile() {

        String sql = "SELECT *\n" +
                     "FROM user_profile\n" +
                     "WHERE id = 1\n";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {

                UserProfile profile = new UserProfile();

                profile.setFullName(resultSet.getString("full_name"));
                profile.setProfessionalTitle(resultSet.getString("professional_title"));
                profile.setUsername(resultSet.getString("username"));
                profile.setEmail(resultSet.getString("email"));
                profile.setPhone(resultSet.getString("phone"));
                profile.setProfilePicturePath(resultSet.getString("profile_picture_path"));
                profile.setBio(resultSet.getString("bio"));
                profile.setGithubUrl(resultSet.getString("github_url"));
                profile.setLinkedinUrl(resultSet.getString("linkedin_url"));
                profile.setPortfolioUrl(resultSet.getString("portfolio_url"));

                return Optional.of(profile);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve user profile.", e);
        }

        return Optional.empty();
    }

    public void saveProfile(UserProfile profile) {

        String sql = "INSERT INTO user_profile (\n" +
                     "    id,\n" +
                     "    full_name,\n" +
                     "    professional_title,\n" +
                     "    username,\n" +
                     "    email,\n" +
                     "    phone,\n" +
                     "    profile_picture_path,\n" +
                     "    bio,\n" +
                     "    github_url,\n" +
                     "    linkedin_url,\n" +
                     "    portfolio_url,\n" +
                     "    created_at,\n" +
                     "    updated_at\n" +
                     ")\n" +
                     "VALUES (\n" +
                     "    1, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,\n" +
                     "    CURRENT_TIMESTAMP,\n" +
                     "    CURRENT_TIMESTAMP\n" +
                     ")\n" +
                     "ON CONFLICT(id) DO UPDATE SET\n" +
                     "    full_name = excluded.full_name,\n" +
                     "    professional_title = excluded.professional_title,\n" +
                     "    username = excluded.username,\n" +
                     "    email = excluded.email,\n" +
                     "    phone = excluded.phone,\n" +
                     "    profile_picture_path = excluded.profile_picture_path,\n" +
                     "    bio = excluded.bio,\n" +
                     "    github_url = excluded.github_url,\n" +
                     "    linkedin_url = excluded.linkedin_url,\n" +
                     "    portfolio_url = excluded.portfolio_url,\n" +
                     "    updated_at = CURRENT_TIMESTAMP\n";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, profile.getFullName());
            statement.setString(2, profile.getProfessionalTitle());
            statement.setString(3, profile.getUsername());
            statement.setString(4, profile.getEmail());
            statement.setString(5, profile.getPhone());
            statement.setString(6, profile.getProfilePicturePath());
            statement.setString(7, profile.getBio());
            statement.setString(8, profile.getGithubUrl());
            statement.setString(9, profile.getLinkedinUrl());
            statement.setString(10, profile.getPortfolioUrl());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save user profile.", e);
        }
    }
}
