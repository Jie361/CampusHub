package org.example.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.backend.entity.User;

@Mapper
public interface UserMapper {

    int insert(User user);

    User findById(@Param("userId") Integer userId);

    User findByStudentId(@Param("studentId") String studentId);

    User findByPhone(@Param("phone") String phone);

    int updateProfile(
            @Param("userId") Integer userId,
            @Param("nickname") String nickname,
            @Param("avatarUrl") String avatarUrl);

    int updateCreditScore(@Param("userId") Integer userId, @Param("delta") Integer delta);
}
