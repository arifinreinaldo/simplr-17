package com.example.dascomprinter;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.util.Log;

public class BluetoothScanner {


    private static final String TAG = "BluetoothScanner";
    private BluetoothAdapter bluetoothAdapter;
    private Context context;
    private String targetDeviceAddress;
    private boolean deviceFound = false;

    public BluetoothScanner(Context context, String targetDeviceAddress) {
        this.context = context;
        this.targetDeviceAddress = targetDeviceAddress;
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        // Ensure Bluetooth is enabled
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
            Log.e(TAG, "Bluetooth is not available or not enabled.");
        }
    }

    // Start scanning for devices
    public void startScan() {
        if (bluetoothAdapter == null) return;

        // Register receiver for discovering devices
        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
        context.registerReceiver(receiver, filter);

        // Start Bluetooth discovery
        bluetoothAdapter.startDiscovery();
    }

    // BroadcastReceiver to handle found devices
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                System.out.println("Bluetooth device address : " + device.getAddress());
                System.out.println("Target device address : " + targetDeviceAddress);
                System.out.println("Bluetooth device : " + device.getName());
                if (device.getAddress().equals(targetDeviceAddress)) {
                    deviceFound = true;
                    Log.d(TAG, "Target Bluetooth device is available: " + device.getName());
                    bluetoothAdapter.cancelDiscovery(); // Stop discovery once found
                    context.unregisterReceiver(this); // Unregister receiver
                }
            }
        }
    };

    public boolean isDeviceFound() {
        return deviceFound;
    }


}
