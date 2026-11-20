package com.orblabs.zaped.storage.di

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.orblabs.zaped.storage.db.ZapedDatabase
import com.orblabs.zaped.storage.db.dao.TaskDao
import com.orblabs.zaped.storage.preferences.AppPreferences
import com.orblabs.zaped.storage.preferences.AppPreferencesImpl
import com.orblabs.zaped.storage.secure.EncryptedStorageImpl
import com.orblabs.zaped.storage.secure.SecureStorage
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class StorageModule {

    @Binds
    @Singleton
    abstract fun bindSecureStorage(impl: EncryptedStorageImpl): SecureStorage

    @Binds
    @Singleton
    abstract fun bindAppPreferences(impl: AppPreferencesImpl): AppPreferences

    companion object {
        private const val ENCRYPTED_PREFS_FILE_NAME = "zaped_encrypted_prefs"
        private const val DATASTORE_FILE_NAME = "zaped_app_preferences"

        @Provides
        @Singleton
        fun provideMasterKey(
            @ApplicationContext context: Context
        ): MasterKey {
            return MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
        }

        @Provides
        @Singleton
        fun provideEncryptedSharedPreferences(
            @ApplicationContext context: Context,
            masterKey: MasterKey
        ): SharedPreferences {
            return EncryptedSharedPreferences.create(
                context,
                ENCRYPTED_PREFS_FILE_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }

        @Provides
        @Singleton
        fun provideDataStore(
            @ApplicationContext context: Context
        ): DataStore<Preferences> {
            return PreferenceDataStoreFactory.create(
                produceFile = { context.preferencesDataStoreFile(DATASTORE_FILE_NAME) }
            )
        }

        @Provides
        @Singleton
        fun provideZapedDatabase(
            @ApplicationContext context: Context
        ): ZapedDatabase {
            return Room.databaseBuilder(
                context,
                ZapedDatabase::class.java,
                ZapedDatabase.DATABASE_NAME
            ).build()
        }

        @Provides
        @Singleton
        fun provideTaskDao(
            database: ZapedDatabase
        ): TaskDao {
            return database.taskDao()
        }
    }
}
