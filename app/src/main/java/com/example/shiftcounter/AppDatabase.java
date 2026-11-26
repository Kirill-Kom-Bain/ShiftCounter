package com.example.shiftcounter;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// Указываем список сущностей (у нас пока одна — ShiftEntity) и версию базы
@Database(entities = {ShiftEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    // Абстрактный метод, через который Room предоставит нам DAO
    public abstract ShiftDao shiftDao();

    // Экземпляр синглтона
    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.synchronizedLock) { // Синхронизация для потокобезопасности
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "shift_database" // Имя файла базы данных в памяти устройства
                            )
                            .allowMainThreadQueries() // Для простоты на старте (потом можно вынести в потоки)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    // Вспомогательный объект для блокировки синглтона
    private static final Object synchronizedLock = new Object();
}