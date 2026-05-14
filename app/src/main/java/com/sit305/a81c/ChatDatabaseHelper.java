package com.sit305.a81c;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class ChatDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "chat_history.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_MESSAGES = "messages";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_TEXT = "message_text";
    private static final String COLUMN_SENDER = "sender_type";
    private static final String COLUMN_TIMESTAMP = "timestamp";

    public ChatDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_MESSAGES + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USERNAME + " TEXT NOT NULL, "
                + COLUMN_TEXT + " TEXT NOT NULL, "
                + COLUMN_SENDER + " TEXT NOT NULL, "
                + COLUMN_TIMESTAMP + " INTEGER NOT NULL"
                + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MESSAGES);
        onCreate(db);
    }

    public ChatMessage insertMessage(String username, String text, String sender, long timestamp) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_TEXT, text);
        values.put(COLUMN_SENDER, sender);
        values.put(COLUMN_TIMESTAMP, timestamp);
        long id = db.insert(TABLE_MESSAGES, null, values);
        return new ChatMessage(id, username, text, sender, timestamp);
    }

    public List<ChatMessage> getMessagesForUser(String username) {
        List<ChatMessage> messages = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_MESSAGES,
                null,
                COLUMN_USERNAME + " = ?",
                new String[]{username},
                null,
                null,
                COLUMN_TIMESTAMP + " ASC, " + COLUMN_ID + " ASC"
        );

        try {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String storedUsername = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME));
                String text = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEXT));
                String sender = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SENDER));
                long timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP));
                messages.add(new ChatMessage(id, storedUsername, text, sender, timestamp));
            }
        } finally {
            cursor.close();
        }

        return messages;
    }
}
