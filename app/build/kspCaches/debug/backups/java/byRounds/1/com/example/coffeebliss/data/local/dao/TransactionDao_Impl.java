package com.example.coffeebliss.data.local.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.coffeebliss.data.local.entity.MemberTransaction;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class TransactionDao_Impl implements TransactionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<MemberTransaction> __insertionAdapterOfMemberTransaction;

  public TransactionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMemberTransaction = new EntityInsertionAdapter<MemberTransaction>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `transactions` (`id`,`memberId`,`grossAmount`,`discountRate`,`finalAmount`,`pointEarned`,`tierName`,`note`,`date`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MemberTransaction entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getMemberId());
        statement.bindDouble(3, entity.getGrossAmount());
        statement.bindDouble(4, entity.getDiscountRate());
        statement.bindDouble(5, entity.getFinalAmount());
        statement.bindLong(6, entity.getPointEarned());
        statement.bindString(7, entity.getTierName());
        statement.bindString(8, entity.getNote());
        statement.bindLong(9, entity.getDate());
      }
    };
  }

  @Override
  public Object insert(final MemberTransaction transaction,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfMemberTransaction.insertAndReturnId(transaction);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<MemberTransaction>> observeForMember(final long memberId) {
    final String _sql = "SELECT * FROM transactions WHERE memberId = ? ORDER BY date DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, memberId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"transactions"}, new Callable<List<MemberTransaction>>() {
      @Override
      @NonNull
      public List<MemberTransaction> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMemberId = CursorUtil.getColumnIndexOrThrow(_cursor, "memberId");
          final int _cursorIndexOfGrossAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "grossAmount");
          final int _cursorIndexOfDiscountRate = CursorUtil.getColumnIndexOrThrow(_cursor, "discountRate");
          final int _cursorIndexOfFinalAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "finalAmount");
          final int _cursorIndexOfPointEarned = CursorUtil.getColumnIndexOrThrow(_cursor, "pointEarned");
          final int _cursorIndexOfTierName = CursorUtil.getColumnIndexOrThrow(_cursor, "tierName");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final List<MemberTransaction> _result = new ArrayList<MemberTransaction>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MemberTransaction _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpMemberId;
            _tmpMemberId = _cursor.getLong(_cursorIndexOfMemberId);
            final double _tmpGrossAmount;
            _tmpGrossAmount = _cursor.getDouble(_cursorIndexOfGrossAmount);
            final double _tmpDiscountRate;
            _tmpDiscountRate = _cursor.getDouble(_cursorIndexOfDiscountRate);
            final double _tmpFinalAmount;
            _tmpFinalAmount = _cursor.getDouble(_cursorIndexOfFinalAmount);
            final int _tmpPointEarned;
            _tmpPointEarned = _cursor.getInt(_cursorIndexOfPointEarned);
            final String _tmpTierName;
            _tmpTierName = _cursor.getString(_cursorIndexOfTierName);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final long _tmpDate;
            _tmpDate = _cursor.getLong(_cursorIndexOfDate);
            _item = new MemberTransaction(_tmpId,_tmpMemberId,_tmpGrossAmount,_tmpDiscountRate,_tmpFinalAmount,_tmpPointEarned,_tmpTierName,_tmpNote,_tmpDate);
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
