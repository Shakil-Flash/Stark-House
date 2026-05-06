package com.flash.starkhouse.di

import android.content.Context
import androidx.room.Room
import com.flash.starkhouse.data.local.database.AppDatabase
import com.flash.starkhouse.data.local.database.CartDao
import com.flash.starkhouse.data.local.datastore.TokenManager
import com.flash.starkhouse.data.local.datastore.FavoritesManager
import com.flash.starkhouse.data.local.datastore.AddressManager
import com.flash.starkhouse.data.local.datastore.ThemeManager
import com.flash.starkhouse.data.local.datastore.OrderManager
import com.flash.starkhouse.data.remote.AuthInterceptor
import com.flash.starkhouse.data.remote.api.AuthApi
import com.flash.starkhouse.data.remote.api.OrderApi
import com.flash.starkhouse.data.remote.api.ProductApi
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val BASE_URL = "https://api.escuelajs.co/api/v1/"

    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder()
        .setLenient()
        .create()

    @Provides
    @Singleton
    fun provideTokenManager(@ApplicationContext context: Context): TokenManager = TokenManager(context)

    @Provides
    @Singleton
    fun provideFavoritesManager(@ApplicationContext context: Context): FavoritesManager = FavoritesManager(context)

    @Provides
    @Singleton
    fun provideAddressManager(@ApplicationContext context: Context, gson: Gson): AddressManager = AddressManager(context, gson)

    @Provides
    @Singleton
    fun provideOrderManager(@ApplicationContext context: Context, gson: Gson): OrderManager = OrderManager(context, gson)

    @Provides
    @Singleton
    fun provideThemeManager(@ApplicationContext context: Context): ThemeManager = ThemeManager(context)

    @Provides
    @Singleton
    fun provideAuthInterceptor(tokenManager: TokenManager, gson: Gson): AuthInterceptor =
        AuthInterceptor(tokenManager, gson)

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideProductApi(retrofit: Retrofit): ProductApi =
        retrofit.create(ProductApi::class.java)

    @Provides
    @Singleton
    fun provideOrderApi(retrofit: Retrofit): OrderApi =
        retrofit.create(OrderApi::class.java)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "starkhouse_db"
        ).build()

    @Provides
    @Singleton
    fun provideCartDao(database: AppDatabase): CartDao =
        database.cartDao()
}