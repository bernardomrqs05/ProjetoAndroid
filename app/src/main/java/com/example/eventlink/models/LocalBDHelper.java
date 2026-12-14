package com.example.eventlink.models;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class LocalBDHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "eventlink_db";
    private static final int DB_VERSION = 2;
    private static final String TABLE_NAME = "locais";

    private static final String ID = "id";
    private static final String NOME = "nome";
    private static final String DESCRICAO = "descricao";
    private static final String FOTO_CAPA_URL = "foto_capa_url";
    private static final String MORADA = "morada";
    private static final String CIDADE = "cidade";
    private static final String CODIGO_POSTAL = "codigo_postal";
    private static final String CAPACIDADE_TOTAL = "capacidade_total";
    private static final String PRECO_ALUGUER_BASE = "preco_aluguer_base";
    private static final String ATIVO = "ativo";

    private final SQLiteDatabase db;

    public LocalBDHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.db = this.getWritableDatabase();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sqlCreateTable = "CREATE TABLE " + TABLE_NAME + " (" +
                ID + " INTEGER PRIMARY KEY, " +
                NOME + " TEXT NOT NULL, " +
                DESCRICAO + " TEXT, " +
                FOTO_CAPA_URL + " TEXT, " +
                MORADA + " TEXT, " +
                CIDADE + " TEXT, " +
                CODIGO_POSTAL + " TEXT, " +
                CAPACIDADE_TOTAL + " INTEGER, " +
                PRECO_ALUGUER_BASE + " REAL, " +
                ATIVO + " INTEGER" +
                ");";
        db.execSQL(sqlCreateTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        this.onCreate(db);
    }

    public void adicionarLocalBD(Local local) {
        ContentValues values = new ContentValues();
        values.put(ID, local.getId());
        values.put(NOME, local.getNome());
        values.put(DESCRICAO, local.getDescricao());
        values.put(FOTO_CAPA_URL, local.getFotoCapaUrl());
        values.put(MORADA, local.getMorada());
        values.put(CIDADE, local.getCidade());
        values.put(CODIGO_POSTAL, local.getCodigoPostal());
        values.put(CAPACIDADE_TOTAL, local.getCapacidadeTotal());
        values.put(PRECO_ALUGUER_BASE, local.getPrecoAluguerBase());
        values.put(ATIVO, local.getAtivo());

        this.db.insert(TABLE_NAME, null, values);
    }

    public void removerAllLocaisBD() {
        this.db.delete(TABLE_NAME, null, null);
    }

    public ArrayList<Local> getAllLocaisBD() {
        ArrayList<Local> locais = new ArrayList<>();
        Cursor cursor = this.db.query(TABLE_NAME,
                new String[]{ID, NOME, DESCRICAO, FOTO_CAPA_URL, MORADA, CIDADE, CODIGO_POSTAL, CAPACIDADE_TOTAL, PRECO_ALUGUER_BASE, ATIVO},
                null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                Local local = new Local(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6),
                        cursor.getInt(7),
                        cursor.getDouble(8),
                        cursor.getInt(9)
                );
                locais.add(local);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return locais;
    }
}