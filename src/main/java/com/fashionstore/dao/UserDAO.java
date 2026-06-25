package com.fashionstore.dao;

import java.util.List;
import com.fashionstore.model.User;

public interface UserDAO {

    boolean addUser(User user);

    User getUserById(int userId);

    User getUserByEmail(String email);
    
    User getUserByPhone(String phone);
    
    List<User> getAllUsers();

    boolean updateUser(User user);

    boolean updatePassword(int userId, String newPassword);

    boolean deleteUser(int userId);

    boolean isEmailExists(String email);
  
    boolean isEmailPhone(String phone);
    

    User loginUser(String email, String password);
}