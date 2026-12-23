package com.company.employeetracker.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Double;
import java.lang.Exception;
import java.lang.Float;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class LocationDao_Impl implements LocationDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PendingLocationEntity> __insertionAdapterOfPendingLocationEntity;

  public LocationDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPendingLocationEntity = new EntityInsertionAdapter<PendingLocationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `pending_locations` (`clientPointId`,`sessionId`,`latitude`,`longitude`,`accuracy`,`speed`,`bearing`,`altitude`,`batteryPct`,`connectivityStatus`,`permissionStatus`,`recordedAtIso`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PendingLocationEntity entity) {
        if (entity.getClientPointId() == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.getClientPointId());
        }
        if (entity.getSessionId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.getSessionId());
        }
        statement.bindDouble(3, entity.getLatitude());
        statement.bindDouble(4, entity.getLongitude());
        if (entity.getAccuracy() == null) {
          statement.bindNull(5);
        } else {
          statement.bindDouble(5, entity.getAccuracy());
        }
        if (entity.getSpeed() == null) {
          statement.bindNull(6);
        } else {
          statement.bindDouble(6, entity.getSpeed());
        }
        if (entity.getBearing() == null) {
          statement.bindNull(7);
        } else {
          statement.bindDouble(7, entity.getBearing());
        }
        if (entity.getAltitude() == null) {
          statement.bindNull(8);
        } else {
          statement.bindDouble(8, entity.getAltitude());
        }
        if (entity.getBatteryPct() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getBatteryPct());
        }
        if (entity.getConnectivityStatus() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getConnectivityStatus());
        }
        if (entity.getPermissionStatus() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getPermissionStatus());
        }
        if (entity.getRecordedAtIso() == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.getRecordedAtIso());
        }
      }
    };
  }

  @Override
  public Object insert(final PendingLocationEntity point,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfPendingLocationEntity.insert(point);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getPending(final int limit,
      final Continuation<? super List<PendingLocationEntity>> $completion) {
    final String _sql = "SELECT * FROM pending_locations ORDER BY recordedAtIso ASC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PendingLocationEntity>>() {
      @Override
      @NonNull
      public List<PendingLocationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfClientPointId = CursorUtil.getColumnIndexOrThrow(_cursor, "clientPointId");
          final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
          final int _cursorIndexOfLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "latitude");
          final int _cursorIndexOfLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "longitude");
          final int _cursorIndexOfAccuracy = CursorUtil.getColumnIndexOrThrow(_cursor, "accuracy");
          final int _cursorIndexOfSpeed = CursorUtil.getColumnIndexOrThrow(_cursor, "speed");
          final int _cursorIndexOfBearing = CursorUtil.getColumnIndexOrThrow(_cursor, "bearing");
          final int _cursorIndexOfAltitude = CursorUtil.getColumnIndexOrThrow(_cursor, "altitude");
          final int _cursorIndexOfBatteryPct = CursorUtil.getColumnIndexOrThrow(_cursor, "batteryPct");
          final int _cursorIndexOfConnectivityStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "connectivityStatus");
          final int _cursorIndexOfPermissionStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "permissionStatus");
          final int _cursorIndexOfRecordedAtIso = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedAtIso");
          final List<PendingLocationEntity> _result = new ArrayList<PendingLocationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PendingLocationEntity _item;
            final String _tmpClientPointId;
            if (_cursor.isNull(_cursorIndexOfClientPointId)) {
              _tmpClientPointId = null;
            } else {
              _tmpClientPointId = _cursor.getString(_cursorIndexOfClientPointId);
            }
            final Integer _tmpSessionId;
            if (_cursor.isNull(_cursorIndexOfSessionId)) {
              _tmpSessionId = null;
            } else {
              _tmpSessionId = _cursor.getInt(_cursorIndexOfSessionId);
            }
            final double _tmpLatitude;
            _tmpLatitude = _cursor.getDouble(_cursorIndexOfLatitude);
            final double _tmpLongitude;
            _tmpLongitude = _cursor.getDouble(_cursorIndexOfLongitude);
            final Float _tmpAccuracy;
            if (_cursor.isNull(_cursorIndexOfAccuracy)) {
              _tmpAccuracy = null;
            } else {
              _tmpAccuracy = _cursor.getFloat(_cursorIndexOfAccuracy);
            }
            final Float _tmpSpeed;
            if (_cursor.isNull(_cursorIndexOfSpeed)) {
              _tmpSpeed = null;
            } else {
              _tmpSpeed = _cursor.getFloat(_cursorIndexOfSpeed);
            }
            final Float _tmpBearing;
            if (_cursor.isNull(_cursorIndexOfBearing)) {
              _tmpBearing = null;
            } else {
              _tmpBearing = _cursor.getFloat(_cursorIndexOfBearing);
            }
            final Double _tmpAltitude;
            if (_cursor.isNull(_cursorIndexOfAltitude)) {
              _tmpAltitude = null;
            } else {
              _tmpAltitude = _cursor.getDouble(_cursorIndexOfAltitude);
            }
            final Integer _tmpBatteryPct;
            if (_cursor.isNull(_cursorIndexOfBatteryPct)) {
              _tmpBatteryPct = null;
            } else {
              _tmpBatteryPct = _cursor.getInt(_cursorIndexOfBatteryPct);
            }
            final String _tmpConnectivityStatus;
            if (_cursor.isNull(_cursorIndexOfConnectivityStatus)) {
              _tmpConnectivityStatus = null;
            } else {
              _tmpConnectivityStatus = _cursor.getString(_cursorIndexOfConnectivityStatus);
            }
            final String _tmpPermissionStatus;
            if (_cursor.isNull(_cursorIndexOfPermissionStatus)) {
              _tmpPermissionStatus = null;
            } else {
              _tmpPermissionStatus = _cursor.getString(_cursorIndexOfPermissionStatus);
            }
            final String _tmpRecordedAtIso;
            if (_cursor.isNull(_cursorIndexOfRecordedAtIso)) {
              _tmpRecordedAtIso = null;
            } else {
              _tmpRecordedAtIso = _cursor.getString(_cursorIndexOfRecordedAtIso);
            }
            _item = new PendingLocationEntity(_tmpClientPointId,_tmpSessionId,_tmpLatitude,_tmpLongitude,_tmpAccuracy,_tmpSpeed,_tmpBearing,_tmpAltitude,_tmpBatteryPct,_tmpConnectivityStatus,_tmpPermissionStatus,_tmpRecordedAtIso);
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
  public Object deleteByIds(final List<String> ids, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
        _stringBuilder.append("DELETE FROM pending_locations WHERE clientPointId IN (");
        final int _inputSize = ids.size();
        StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
        _stringBuilder.append(")");
        final String _sql = _stringBuilder.toString();
        final SupportSQLiteStatement _stmt = __db.compileStatement(_sql);
        int _argIndex = 1;
        for (String _item : ids) {
          if (_item == null) {
            _stmt.bindNull(_argIndex);
          } else {
            _stmt.bindString(_argIndex, _item);
          }
          _argIndex++;
        }
        __db.beginTransaction();
        try {
          _stmt.executeUpdateDelete();
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
