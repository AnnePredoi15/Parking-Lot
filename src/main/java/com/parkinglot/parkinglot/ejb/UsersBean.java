package com.parkinglot.parkinglot.ejb;

import com.parkinglot.parkinglot.common.UserDto;
import com.parkinglot.parkinglot.entities.User;
import com.parkinglot.parkinglot.entities.UserGroup;
import jakarta.ejb.EJBException;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;

@Stateless
public class UsersBean {
    private static final Logger LOG = Logger.getLogger(UsersBean.class.getName());

    public static final String[] USER_GROUPS =
            {"READ_CARS", "WRITE_CARS", "READ_USERS", "WRITE_USERS", "INVOICING"};

    @PersistenceContext
    EntityManager entityManager;

    @Inject
    PasswordBean passwordBean;

    public List<UserDto> findAllUsers() {
        LOG.info("findAllUsers");
        try {
            TypedQuery<User> typedQuery = entityManager.createQuery("SELECT u FROM User u", User.class);
            List<User> users = typedQuery.getResultList();
            return copyUsersToDto(users);
        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }

    public void createUser(String username, String email, String password, Collection<String> groups) {
        LOG.info("createUser");

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setPassword(passwordBean.convertToSha256(password));
        entityManager.persist(newUser);

        assignGroupsToUser(username, groups);
    }

    public UserDto findById(Long userId) {
        LOG.info("findById");
        User user = entityManager.find(User.class, userId);
        return new UserDto(user.getId(), user.getUsername(), user.getEmail());
    }

    public Collection<String> findUserGroupsByUsername(String username) {
        LOG.info("findUserGroupsByUsername");
        return entityManager
                .createQuery("SELECT ug.userGroup FROM UserGroup ug WHERE ug.username = :username", String.class)
                .setParameter("username", username)
                .getResultList();
    }

    public void updateUser(Long userId, String username, String email, String password, Collection<String> groups) {
        LOG.info("updateUser");

        User user = entityManager.find(User.class, userId);
        String oldUsername = user.getUsername();
        user.setUsername(username);
        user.setEmail(email);
        // the password is changed only if a new one was typed in
        if (password != null && !password.isEmpty()) {
            user.setPassword(passwordBean.convertToSha256(password));
        }

        entityManager.createQuery("DELETE FROM UserGroup ug WHERE ug.username = :username")
                .setParameter("username", oldUsername)
                .executeUpdate();
        assignGroupsToUser(username, groups);
    }

    public Collection<String> findUsernamesByUserIds(Collection<Long> userIds) {
        LOG.info("findUsernamesByUserIds");
        List<String> usernames =
                entityManager.createQuery("SELECT u.username FROM User u WHERE u.id IN :userIds", String.class)
                        .setParameter("userIds", userIds)
                        .getResultList();
        return usernames;
    }

    private void assignGroupsToUser(String username, Collection<String> groups) {
        LOG.info("assignGroupsToUser");

        for (String group : groups) {
            UserGroup userGroup = new UserGroup();
            userGroup.setUsername(username);
            userGroup.setUserGroup(group);
            entityManager.persist(userGroup);
        }
    }

    private List<UserDto> copyUsersToDto(List<User> users) {
        List<UserDto> userDtos = new ArrayList<>();
        for (User user : users) {
            userDtos.add(new UserDto(user.getId(), user.getUsername(), user.getEmail()));
        }
        return userDtos;
    }
}
