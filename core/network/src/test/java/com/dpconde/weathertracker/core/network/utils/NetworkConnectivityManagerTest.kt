package com.dpconde.weathertracker.core.network.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NetworkConnectivityManagerTest {

    private lateinit var networkConnectivityManager: NetworkConnectivityManager
    private lateinit var context: Context
    private lateinit var connectivityManager: ConnectivityManager
    private lateinit var network: Network
    private lateinit var networkCapabilities: NetworkCapabilities

    @Before
    fun setUp() {
        context = mockk()
        connectivityManager = mockk()
        network = mockk()
        networkCapabilities = mockk()

        every { context.getSystemService(Context.CONNECTIVITY_SERVICE) } returns connectivityManager

        networkConnectivityManager = NetworkConnectivityManager(context)
    }

    @Test
    fun `isNetworkAvailable should return true when WiFi is available`() {
        every { connectivityManager.activeNetwork } returns network
        every { connectivityManager.getNetworkCapabilities(network) } returns networkCapabilities
        every { networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) } returns true
        every { networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) } returns false
        every { networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) } returns false

        val result = networkConnectivityManager.isNetworkAvailable()

        assertTrue(result)
    }

    @Test
    fun `isNetworkAvailable should return true when Cellular is available`() {
        every { connectivityManager.activeNetwork } returns network
        every { connectivityManager.getNetworkCapabilities(network) } returns networkCapabilities
        every { networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) } returns false
        every { networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) } returns true
        every { networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) } returns false

        val result = networkConnectivityManager.isNetworkAvailable()

        assertTrue(result)
    }

    @Test
    fun `isNetworkAvailable should return true when Ethernet is available`() {
        every { connectivityManager.activeNetwork } returns network
        every { connectivityManager.getNetworkCapabilities(network) } returns networkCapabilities
        every { networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) } returns false
        every { networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) } returns false
        every { networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) } returns true

        val result = networkConnectivityManager.isNetworkAvailable()

        assertTrue(result)
    }

    @Test
    fun `isNetworkAvailable should return false when no network is active`() {
        every { connectivityManager.activeNetwork } returns null

        val result = networkConnectivityManager.isNetworkAvailable()

        assertFalse(result)
    }

    @Test
    fun `isNetworkAvailable should return false when network capabilities are null`() {
        every { connectivityManager.activeNetwork } returns network
        every { connectivityManager.getNetworkCapabilities(network) } returns null

        val result = networkConnectivityManager.isNetworkAvailable()

        assertFalse(result)
    }

    @Test
    fun `isNetworkAvailable should return false when no supported transport is available`() {
        every { connectivityManager.activeNetwork } returns network
        every { connectivityManager.getNetworkCapabilities(network) } returns networkCapabilities
        every { networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) } returns false
        every { networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) } returns false
        every { networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) } returns false

        val result = networkConnectivityManager.isNetworkAvailable()

        assertFalse(result)
    }

    @Test
    fun `NetworkStatus Available should have isConnected true`() {
        val status = NetworkStatus.Available
        assertTrue(status.isConnected)
    }

    @Test
    fun `NetworkStatus Limited should have isConnected false`() {
        val status = NetworkStatus.Limited
        assertFalse(status.isConnected)
    }

    @Test
    fun `NetworkStatus Lost should have isConnected false`() {
        val status = NetworkStatus.Lost
        assertFalse(status.isConnected)
    }

}