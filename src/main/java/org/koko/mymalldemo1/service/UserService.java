package org.koko.mymalldemo1.service;

import org.koko.mymalldemo1.dto.AddressParam;
import org.koko.mymalldemo1.dto.RegisterParam;
import org.koko.mymalldemo1.model.Address;
import org.koko.mymalldemo1.model.User;

import java.util.List;

public interface UserService {

    User register(RegisterParam param);

    String login(String username, String password);

    User getCurrentUser(String username);

    User updateUser(User user);

    void changePassword(String username, String oldPassword, String newPassword);

    Address addAddress(Long userId, AddressParam param);

    List<Address> getAddressList(Long userId);

    void deleteAddress(Long userId, Long addressId);
}