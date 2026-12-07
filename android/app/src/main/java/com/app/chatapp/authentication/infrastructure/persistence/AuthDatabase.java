package com.app.chatapp.authentication.infrastructure.persistence;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {AuthUserEntity.class}, version = 2, exportSchema = false)
public abstract class AuthDatabase extends RoomDatabase {
    public abstract AuthUserDao authUserDao();
}
