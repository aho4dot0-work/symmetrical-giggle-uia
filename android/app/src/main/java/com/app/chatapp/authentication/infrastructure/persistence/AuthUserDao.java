package com.app.chatapp.authentication.infrastructure.persistence;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface AuthUserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(AuthUserEntity authUserEntity);

    @Query("SELECT * FROM auth_user LIMIT 1")
    AuthUserEntity getLastUser();

    @Query("SELECT * FROM auth_user LIMIT 1")
    androidx.lifecycle.LiveData<AuthUserEntity> getLastUserLive();

    @Query("DELETE FROM auth_user")
    void clearAll();
}
