package com.nothing.launcher.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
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
public final class HomeScreenDao_Impl implements HomeScreenDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<HomeScreenEntity> __insertionAdapterOfHomeScreenEntity;

  private final EntityDeletionOrUpdateAdapter<HomeScreenEntity> __updateAdapterOfHomeScreenEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByPackage;

  private final SharedSQLiteStatement __preparedStmtOfMove;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public HomeScreenDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfHomeScreenEntity = new EntityInsertionAdapter<HomeScreenEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `home_screen_items` (`id`,`packageName`,`activityName`,`label`,`page`,`row`,`col`,`isDock`,`isWidget`,`widgetId`,`addedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final HomeScreenEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getPackageName());
        statement.bindString(3, entity.getActivityName());
        statement.bindString(4, entity.getLabel());
        statement.bindLong(5, entity.getPage());
        statement.bindLong(6, entity.getRow());
        statement.bindLong(7, entity.getCol());
        final int _tmp = entity.isDock() ? 1 : 0;
        statement.bindLong(8, _tmp);
        final int _tmp_1 = entity.isWidget() ? 1 : 0;
        statement.bindLong(9, _tmp_1);
        statement.bindLong(10, entity.getWidgetId());
        statement.bindLong(11, entity.getAddedAt());
      }
    };
    this.__updateAdapterOfHomeScreenEntity = new EntityDeletionOrUpdateAdapter<HomeScreenEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `home_screen_items` SET `id` = ?,`packageName` = ?,`activityName` = ?,`label` = ?,`page` = ?,`row` = ?,`col` = ?,`isDock` = ?,`isWidget` = ?,`widgetId` = ?,`addedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final HomeScreenEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getPackageName());
        statement.bindString(3, entity.getActivityName());
        statement.bindString(4, entity.getLabel());
        statement.bindLong(5, entity.getPage());
        statement.bindLong(6, entity.getRow());
        statement.bindLong(7, entity.getCol());
        final int _tmp = entity.isDock() ? 1 : 0;
        statement.bindLong(8, _tmp);
        final int _tmp_1 = entity.isWidget() ? 1 : 0;
        statement.bindLong(9, _tmp_1);
        statement.bindLong(10, entity.getWidgetId());
        statement.bindLong(11, entity.getAddedAt());
        statement.bindString(12, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM home_screen_items WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteByPackage = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM home_screen_items WHERE packageName = ?";
        return _query;
      }
    };
    this.__preparedStmtOfMove = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        UPDATE home_screen_items\n"
                + "        SET page = ?, `row` = ?, `col` = ?\n"
                + "        WHERE id = ?\n"
                + "        ";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM home_screen_items";
        return _query;
      }
    };
  }

  @Override
  public Object upsert(final HomeScreenEntity item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfHomeScreenEntity.insert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final HomeScreenEntity item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfHomeScreenEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteById(final String id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfDeleteById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteByPackage(final String packageName,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByPackage.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, packageName);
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
          __preparedStmtOfDeleteByPackage.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object move(final String id, final int page, final int row, final int col,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMove.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, page);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, row);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, col);
        _argIndex = 4;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfMove.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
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
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<HomeScreenEntity>> observeGridItems() {
    final String _sql = "\n"
            + "        SELECT * FROM home_screen_items\n"
            + "        WHERE isDock = 0 AND isWidget = 0\n"
            + "        ORDER BY page ASC, `row` ASC, `col` ASC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"home_screen_items"}, new Callable<List<HomeScreenEntity>>() {
      @Override
      @NonNull
      public List<HomeScreenEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPackageName = CursorUtil.getColumnIndexOrThrow(_cursor, "packageName");
          final int _cursorIndexOfActivityName = CursorUtil.getColumnIndexOrThrow(_cursor, "activityName");
          final int _cursorIndexOfLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "label");
          final int _cursorIndexOfPage = CursorUtil.getColumnIndexOrThrow(_cursor, "page");
          final int _cursorIndexOfRow = CursorUtil.getColumnIndexOrThrow(_cursor, "row");
          final int _cursorIndexOfCol = CursorUtil.getColumnIndexOrThrow(_cursor, "col");
          final int _cursorIndexOfIsDock = CursorUtil.getColumnIndexOrThrow(_cursor, "isDock");
          final int _cursorIndexOfIsWidget = CursorUtil.getColumnIndexOrThrow(_cursor, "isWidget");
          final int _cursorIndexOfWidgetId = CursorUtil.getColumnIndexOrThrow(_cursor, "widgetId");
          final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "addedAt");
          final List<HomeScreenEntity> _result = new ArrayList<HomeScreenEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HomeScreenEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpPackageName;
            _tmpPackageName = _cursor.getString(_cursorIndexOfPackageName);
            final String _tmpActivityName;
            _tmpActivityName = _cursor.getString(_cursorIndexOfActivityName);
            final String _tmpLabel;
            _tmpLabel = _cursor.getString(_cursorIndexOfLabel);
            final int _tmpPage;
            _tmpPage = _cursor.getInt(_cursorIndexOfPage);
            final int _tmpRow;
            _tmpRow = _cursor.getInt(_cursorIndexOfRow);
            final int _tmpCol;
            _tmpCol = _cursor.getInt(_cursorIndexOfCol);
            final boolean _tmpIsDock;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDock);
            _tmpIsDock = _tmp != 0;
            final boolean _tmpIsWidget;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsWidget);
            _tmpIsWidget = _tmp_1 != 0;
            final int _tmpWidgetId;
            _tmpWidgetId = _cursor.getInt(_cursorIndexOfWidgetId);
            final long _tmpAddedAt;
            _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
            _item = new HomeScreenEntity(_tmpId,_tmpPackageName,_tmpActivityName,_tmpLabel,_tmpPage,_tmpRow,_tmpCol,_tmpIsDock,_tmpIsWidget,_tmpWidgetId,_tmpAddedAt);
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

  @Override
  public Flow<List<HomeScreenEntity>> observeDockItems() {
    final String _sql = "SELECT * FROM home_screen_items WHERE isDock = 1 ORDER BY `col` ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"home_screen_items"}, new Callable<List<HomeScreenEntity>>() {
      @Override
      @NonNull
      public List<HomeScreenEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPackageName = CursorUtil.getColumnIndexOrThrow(_cursor, "packageName");
          final int _cursorIndexOfActivityName = CursorUtil.getColumnIndexOrThrow(_cursor, "activityName");
          final int _cursorIndexOfLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "label");
          final int _cursorIndexOfPage = CursorUtil.getColumnIndexOrThrow(_cursor, "page");
          final int _cursorIndexOfRow = CursorUtil.getColumnIndexOrThrow(_cursor, "row");
          final int _cursorIndexOfCol = CursorUtil.getColumnIndexOrThrow(_cursor, "col");
          final int _cursorIndexOfIsDock = CursorUtil.getColumnIndexOrThrow(_cursor, "isDock");
          final int _cursorIndexOfIsWidget = CursorUtil.getColumnIndexOrThrow(_cursor, "isWidget");
          final int _cursorIndexOfWidgetId = CursorUtil.getColumnIndexOrThrow(_cursor, "widgetId");
          final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "addedAt");
          final List<HomeScreenEntity> _result = new ArrayList<HomeScreenEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HomeScreenEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpPackageName;
            _tmpPackageName = _cursor.getString(_cursorIndexOfPackageName);
            final String _tmpActivityName;
            _tmpActivityName = _cursor.getString(_cursorIndexOfActivityName);
            final String _tmpLabel;
            _tmpLabel = _cursor.getString(_cursorIndexOfLabel);
            final int _tmpPage;
            _tmpPage = _cursor.getInt(_cursorIndexOfPage);
            final int _tmpRow;
            _tmpRow = _cursor.getInt(_cursorIndexOfRow);
            final int _tmpCol;
            _tmpCol = _cursor.getInt(_cursorIndexOfCol);
            final boolean _tmpIsDock;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDock);
            _tmpIsDock = _tmp != 0;
            final boolean _tmpIsWidget;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsWidget);
            _tmpIsWidget = _tmp_1 != 0;
            final int _tmpWidgetId;
            _tmpWidgetId = _cursor.getInt(_cursorIndexOfWidgetId);
            final long _tmpAddedAt;
            _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
            _item = new HomeScreenEntity(_tmpId,_tmpPackageName,_tmpActivityName,_tmpLabel,_tmpPage,_tmpRow,_tmpCol,_tmpIsDock,_tmpIsWidget,_tmpWidgetId,_tmpAddedAt);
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

  @Override
  public Flow<List<HomeScreenEntity>> observeWidgetItems() {
    final String _sql = "SELECT * FROM home_screen_items WHERE isWidget = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"home_screen_items"}, new Callable<List<HomeScreenEntity>>() {
      @Override
      @NonNull
      public List<HomeScreenEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPackageName = CursorUtil.getColumnIndexOrThrow(_cursor, "packageName");
          final int _cursorIndexOfActivityName = CursorUtil.getColumnIndexOrThrow(_cursor, "activityName");
          final int _cursorIndexOfLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "label");
          final int _cursorIndexOfPage = CursorUtil.getColumnIndexOrThrow(_cursor, "page");
          final int _cursorIndexOfRow = CursorUtil.getColumnIndexOrThrow(_cursor, "row");
          final int _cursorIndexOfCol = CursorUtil.getColumnIndexOrThrow(_cursor, "col");
          final int _cursorIndexOfIsDock = CursorUtil.getColumnIndexOrThrow(_cursor, "isDock");
          final int _cursorIndexOfIsWidget = CursorUtil.getColumnIndexOrThrow(_cursor, "isWidget");
          final int _cursorIndexOfWidgetId = CursorUtil.getColumnIndexOrThrow(_cursor, "widgetId");
          final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "addedAt");
          final List<HomeScreenEntity> _result = new ArrayList<HomeScreenEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HomeScreenEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpPackageName;
            _tmpPackageName = _cursor.getString(_cursorIndexOfPackageName);
            final String _tmpActivityName;
            _tmpActivityName = _cursor.getString(_cursorIndexOfActivityName);
            final String _tmpLabel;
            _tmpLabel = _cursor.getString(_cursorIndexOfLabel);
            final int _tmpPage;
            _tmpPage = _cursor.getInt(_cursorIndexOfPage);
            final int _tmpRow;
            _tmpRow = _cursor.getInt(_cursorIndexOfRow);
            final int _tmpCol;
            _tmpCol = _cursor.getInt(_cursorIndexOfCol);
            final boolean _tmpIsDock;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDock);
            _tmpIsDock = _tmp != 0;
            final boolean _tmpIsWidget;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsWidget);
            _tmpIsWidget = _tmp_1 != 0;
            final int _tmpWidgetId;
            _tmpWidgetId = _cursor.getInt(_cursorIndexOfWidgetId);
            final long _tmpAddedAt;
            _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
            _item = new HomeScreenEntity(_tmpId,_tmpPackageName,_tmpActivityName,_tmpLabel,_tmpPage,_tmpRow,_tmpCol,_tmpIsDock,_tmpIsWidget,_tmpWidgetId,_tmpAddedAt);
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

  @Override
  public Object findByPackage(final String packageName,
      final Continuation<? super List<HomeScreenEntity>> $completion) {
    final String _sql = "SELECT * FROM home_screen_items WHERE packageName = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, packageName);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<HomeScreenEntity>>() {
      @Override
      @NonNull
      public List<HomeScreenEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPackageName = CursorUtil.getColumnIndexOrThrow(_cursor, "packageName");
          final int _cursorIndexOfActivityName = CursorUtil.getColumnIndexOrThrow(_cursor, "activityName");
          final int _cursorIndexOfLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "label");
          final int _cursorIndexOfPage = CursorUtil.getColumnIndexOrThrow(_cursor, "page");
          final int _cursorIndexOfRow = CursorUtil.getColumnIndexOrThrow(_cursor, "row");
          final int _cursorIndexOfCol = CursorUtil.getColumnIndexOrThrow(_cursor, "col");
          final int _cursorIndexOfIsDock = CursorUtil.getColumnIndexOrThrow(_cursor, "isDock");
          final int _cursorIndexOfIsWidget = CursorUtil.getColumnIndexOrThrow(_cursor, "isWidget");
          final int _cursorIndexOfWidgetId = CursorUtil.getColumnIndexOrThrow(_cursor, "widgetId");
          final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "addedAt");
          final List<HomeScreenEntity> _result = new ArrayList<HomeScreenEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HomeScreenEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpPackageName;
            _tmpPackageName = _cursor.getString(_cursorIndexOfPackageName);
            final String _tmpActivityName;
            _tmpActivityName = _cursor.getString(_cursorIndexOfActivityName);
            final String _tmpLabel;
            _tmpLabel = _cursor.getString(_cursorIndexOfLabel);
            final int _tmpPage;
            _tmpPage = _cursor.getInt(_cursorIndexOfPage);
            final int _tmpRow;
            _tmpRow = _cursor.getInt(_cursorIndexOfRow);
            final int _tmpCol;
            _tmpCol = _cursor.getInt(_cursorIndexOfCol);
            final boolean _tmpIsDock;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDock);
            _tmpIsDock = _tmp != 0;
            final boolean _tmpIsWidget;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsWidget);
            _tmpIsWidget = _tmp_1 != 0;
            final int _tmpWidgetId;
            _tmpWidgetId = _cursor.getInt(_cursorIndexOfWidgetId);
            final long _tmpAddedAt;
            _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
            _item = new HomeScreenEntity(_tmpId,_tmpPackageName,_tmpActivityName,_tmpLabel,_tmpPage,_tmpRow,_tmpCol,_tmpIsDock,_tmpIsWidget,_tmpWidgetId,_tmpAddedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object dockCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM home_screen_items WHERE isDock = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object occupiedDockCols(final Continuation<? super List<Integer>> $completion) {
    final String _sql = "\n"
            + "        SELECT `col` FROM home_screen_items\n"
            + "        WHERE isDock = 1\n"
            + "        ORDER BY `col` ASC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Integer>>() {
      @Override
      @NonNull
      public List<Integer> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final List<Integer> _result = new ArrayList<Integer>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Integer _item;
            _item = _cursor.getInt(0);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
