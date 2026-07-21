package com.silverguard.app.data.local;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class DailyUsageSummaryDao_Impl implements DailyUsageSummaryDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<DailyUsageSummary> __insertionAdapterOfDailyUsageSummary;

  private final SharedSQLiteStatement __preparedStmtOfDeleteOlderThan;

  public DailyUsageSummaryDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDailyUsageSummary = new EntityInsertionAdapter<DailyUsageSummary>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `daily_usage_summary` (`id`,`date`,`totalScreenTime`,`appCount`,`recordDate`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DailyUsageSummary entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getDate());
        statement.bindLong(3, entity.getTotalScreenTime());
        statement.bindLong(4, entity.getAppCount());
        statement.bindLong(5, entity.getRecordDate());
      }
    };
    this.__preparedStmtOfDeleteOlderThan = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM daily_usage_summary WHERE date < ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertOrUpdate(final DailyUsageSummary summary,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfDailyUsageSummary.insert(summary);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteOlderThan(final String beforeDate,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteOlderThan.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, beforeDate);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteOlderThan.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<DailyUsageSummary> getSummaryByDate(final String date) {
    final String _sql = "SELECT * FROM daily_usage_summary WHERE date = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, date);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_usage_summary"}, new Callable<DailyUsageSummary>() {
      @Override
      @Nullable
      public DailyUsageSummary call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfTotalScreenTime = CursorUtil.getColumnIndexOrThrow(_cursor, "totalScreenTime");
          final int _cursorIndexOfAppCount = CursorUtil.getColumnIndexOrThrow(_cursor, "appCount");
          final int _cursorIndexOfRecordDate = CursorUtil.getColumnIndexOrThrow(_cursor, "recordDate");
          final DailyUsageSummary _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final long _tmpTotalScreenTime;
            _tmpTotalScreenTime = _cursor.getLong(_cursorIndexOfTotalScreenTime);
            final int _tmpAppCount;
            _tmpAppCount = _cursor.getInt(_cursorIndexOfAppCount);
            final long _tmpRecordDate;
            _tmpRecordDate = _cursor.getLong(_cursorIndexOfRecordDate);
            _result = new DailyUsageSummary(_tmpId,_tmpDate,_tmpTotalScreenTime,_tmpAppCount,_tmpRecordDate);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<DailyUsageSummary>> getSummariesByDateRange(final String startDate,
      final String endDate) {
    final String _sql = "SELECT * FROM daily_usage_summary WHERE date BETWEEN ? AND ? ORDER BY date DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, startDate);
    _argIndex = 2;
    _statement.bindString(_argIndex, endDate);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_usage_summary"}, new Callable<List<DailyUsageSummary>>() {
      @Override
      @NonNull
      public List<DailyUsageSummary> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfTotalScreenTime = CursorUtil.getColumnIndexOrThrow(_cursor, "totalScreenTime");
          final int _cursorIndexOfAppCount = CursorUtil.getColumnIndexOrThrow(_cursor, "appCount");
          final int _cursorIndexOfRecordDate = CursorUtil.getColumnIndexOrThrow(_cursor, "recordDate");
          final List<DailyUsageSummary> _result = new ArrayList<DailyUsageSummary>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DailyUsageSummary _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final long _tmpTotalScreenTime;
            _tmpTotalScreenTime = _cursor.getLong(_cursorIndexOfTotalScreenTime);
            final int _tmpAppCount;
            _tmpAppCount = _cursor.getInt(_cursorIndexOfAppCount);
            final long _tmpRecordDate;
            _tmpRecordDate = _cursor.getLong(_cursorIndexOfRecordDate);
            _item = new DailyUsageSummary(_tmpId,_tmpDate,_tmpTotalScreenTime,_tmpAppCount,_tmpRecordDate);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
