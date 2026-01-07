package com.example.dascomprinter;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.dascom.print.ESCPOS;
import com.dascom.print.connection.BluetoothConnection;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    BluetoothConnection connection;

    EditText address;
    Button btn, btnBACK;
    TextView textview;
    ImageView imageView;
    int PERMISSION_REQUEST_CODE = 101;

    String[] values = new String[]{""};
    String barcodeValues = "";
    String macAdrresss = "";

    ArrayList<String> valueList;
    boolean check = false;
    BluetoothScanner scanner;


    @SuppressLint("WrongThread")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        valueList = new ArrayList<>();
        String[] value = new String[]{""};
        String barcodeValue = "";
        String macAdrress = "";


        try {
            Intent intent = getIntent();
//            barcodeValue = intent.getStringExtra("barcodeValue");
            macAdrress = intent.getStringExtra("MACADDRESS");
            value = intent.getStringArrayExtra("VALUE");
        } catch (Exception e) {
            e.printStackTrace();
        }

//        macAdrress = "00:15:83:13:F9:70";

        System.out.println("value : " + value);
        System.out.println("macAdrress : " + macAdrress);

        if (macAdrress != null && !macAdrress.isEmpty()) {
            scanner = new BluetoothScanner(this, macAdrress);
            scanner.startScan();

            BluetoothDeviceChecker checker = new BluetoothDeviceChecker();
            check = checker.isDevicePaired(macAdrress);
        }

//        System.out.println("barcodeValue : " + barcodeValue);
//        if (barcodeValue != null && !barcodeValue.isEmpty()) {
//            barcodeValue = barcodeValue.substring(1);
//        }
//        System.out.println("barcodeValue : " + barcodeValue);

        address = findViewById(R.id.address);
        btn = findViewById(R.id.btn);
        btnBACK = findViewById(R.id.btnBACK);
        textview = findViewById(R.id.textView);
        imageView = findViewById(R.id.imageView);

        if (!checkPermission()) {
            requestPermission();
        }

//        address.setText("5C:66:6C:9C:22:32");

        try {
            System.out.println("check : " + check);

            if (check) {
                doNext(macAdrress, value, barcodeValue);
            } else {
                Handler handler = new Handler();
                String[] finalValue1 = value;
                String finalMacAdrress = macAdrress;
                String finalBarcodeValue1 = barcodeValue;
                handler.postDelayed(new Runnable() {
                    public void run() {
                        try {
                            boolean scan = scanner.isDeviceFound();
                            System.out.println("scan : " + scan);
                            if (scan) {
                                doNext(finalMacAdrress, finalValue1, finalBarcodeValue1);
                            } else {
                                System.out.println("Printer Not Found");
                                openAlert("Printer Not Found.\nAddress is (" + finalMacAdrress + ")");
                            }
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }, 3000);

            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        btnBACK.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        String[] finalValue = value;
        String finalBarcodeValue = barcodeValue;
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (address.getText().toString().trim().isEmpty()) {
                    address.setError("Need MAC Address");
                } else {
                    try {
                        scanner = new BluetoothScanner(getApplicationContext(), address.getText().toString().trim());
                        scanner.startScan();

                        BluetoothDeviceChecker checker = new BluetoothDeviceChecker();
                        check = checker.isDevicePaired(address.getText().toString().trim());

                        if (check) {
                            doNext(address.getText().toString().trim(), finalValue, finalBarcodeValue);
                        } else {

                            Handler handler = new Handler();
                            handler.postDelayed(new Runnable() {
                                public void run() {
                                    try {

                                        boolean scan = scanner.isDeviceFound();
                                        System.out.println("scan : " + scan);
                                        if (scan) {
                                            doNext(address.getText().toString().trim(), finalValue, finalBarcodeValue);

                                        } else {
                                            System.out.println("Printer Not Found");
                                            openAlert("Printer Not Found.\nAddress is (" + address.getText().toString() + ")");

                                        }
                                    } catch (IOException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            }, 3000);


                        }

                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    } /*catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }*/
                }
            }
        });

        address.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                address.setError(null);
            }
        });

    }

    private boolean checkPermission() {

        int result = ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION);
        int result2 = 0;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            result2 = ContextCompat.checkSelfPermission(this, android.Manifest.permission.BLUETOOTH_SCAN);
        }
        int result3 = 0;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            result3 = ContextCompat.checkSelfPermission(this, android.Manifest.permission.BLUETOOTH_CONNECT);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (result == PackageManager.PERMISSION_GRANTED && result2 == PackageManager.PERMISSION_GRANTED && result3 == PackageManager.PERMISSION_GRANTED) {
                return true;
            } else {
                return false;
            }
        } else {
            if (Build.VERSION.SDK_INT == Build.VERSION_CODES.R) {
                if (result == PackageManager.PERMISSION_GRANTED && result2 == PackageManager.PERMISSION_GRANTED && result3 == PackageManager.PERMISSION_GRANTED) {
                    return true;
                } else {
                    return false;
                }
            } else {
                if (result == PackageManager.PERMISSION_GRANTED) {
                    return true;
                } else {
                    return false;
                }
            }

        }
    }

    public void printBarcode(String value, int x, int y, ESCPOS escPos) {
        escPos.printFeed(y);
        escPos.setAbsolutePosition(x);
        boolean result = escPos.sendEqual(generateCode128SetACommand(value, 2, 3, 6));
        if (!result) {
            try {
                throw new Exception("Connection closed by printer");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }


    private void requestPermission() {

        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.M) {

            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT}, PERMISSION_REQUEST_CODE);

            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.BLUETOOTH_CONNECT},
                            101);
                }
            }

        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSION_REQUEST_CODE);
        }


    }


    private void doNext(String trim, String[] value, String barcodeValue) throws IOException {

        try {

            Thread.sleep(100);

            BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            BluetoothDevice bluetoothDevice = bluetoothAdapter.getRemoteDevice(trim);
            System.out.println("bluetoothDevice : " + bluetoothDevice);

            if (bluetoothDevice != null) {
                if (connection == null) {
                    connection = new BluetoothConnection(bluetoothDevice);
                }

                if (!connection.isConnected()) {
                    try {
                        System.out.println("connection : " + connection);
                        connection.connect();
                    } catch (Exception e) {
                        e.printStackTrace();
                        openAlert(e.getLocalizedMessage());
                    }
                }

                System.out.println("connection : " + connection);


                try {
                    while (!connection.isConnected()) {
                        Thread.sleep(100);
                    }


                    if (connection.isConnected()) {
                        ESCPOS escp = new ESCPOS(connection);
                        escp.initializePrinter();


                        if (value != null && value.length != 0) {
                            for (int a = 0; a < value.length; a++) {

                                if (value[a].contains("<barcode>")) {

                                    String barvalue = value[a].replace("<barcode>", "");
                                    barcodeValue = barvalue.replace("</barcode>", "");

                                    if (!barcodeValue.isEmpty()) {
                                        barcodeValue = barcodeValue.substring(1);
                                    }

                                    printBarcode(barcodeValue.toUpperCase() + ".", 70, 5, escp);
                                    escp.printText(barcodeValue.toUpperCase() + "\n", 70, 50);
                                } else {
                                    escp.printText(value[a] + "\n");
                                }
                            }
                        }

                        System.out.println("Result : Print Done");
                    } else {
                        openAlert("Printer Not Connect");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    System.out.println("Exception 2 : " + e.getLocalizedMessage());
                    openAlert(e.getLocalizedMessage());
                }
            } else {
                System.out.println("Result : Printer Not Connect");
                openAlert("Printer Not Connect");

            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Exception 1 : " + e.getLocalizedMessage());
            openAlert(e.getLocalizedMessage());
        }
    }


    public void openAlert(String value) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(this);
        dialog.setCancelable(true);
        dialog.setTitle("Alert!");
        dialog.setMessage(value);
        dialog.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        dialog.show();

    }


    public static byte[] generateCode128SetACommand(
            String barcodeData,
            int moduleWidth,
            int controlFlags,
            int barcodeHeight) {
        // Ensure the data is valid for Set A (ASCII characters)
        if (containsNonASCIIChars(barcodeData)) {
            throw new IllegalArgumentException("Code 128 Set A supports ASCII characters only.");
        }

        // Convert the barcode data to hexadecimal bytes
        byte[] data = convertToCode128SetAHex(barcodeData);

        // Construct the barcode command
        byte[] commandHeader = new byte[]{
                0x1B,
                0x28,
                0x42, // ESC ( B
                0x00,
                0x00, // Placeholder for length (to be filled in later)
                0x06, // Barcode type: Code 128
                (byte) moduleWidth, // Module width
                0x00, // Space adjustment: 0
                convertBarcodeHeight(barcodeHeight),
                0x00,
                (byte) controlFlags, // Control flags
                0x41 // Start character for Code 128 Set A
        };

        // Calculate command length (header length + data length + line feed)
        int commandLength = 6 + data.length;

        // Fill in the length in the command header
        commandHeader[3] = (byte) (commandLength % 256);
        commandHeader[4] = (byte) (commandLength / 256);

        // Generate final command
        byte[] finalCommand = new byte[commandHeader.length + data.length];
        System.arraycopy(commandHeader, 0, finalCommand, 0, commandHeader.length);
        System.arraycopy(data, 0, finalCommand, commandHeader.length, data.length);
        return finalCommand;
    }

    private static boolean containsNonASCIIChars(String str) {
        for (int i = 0; i < str.length(); i++) {
            if (str.charAt(i) < 0x1F || str.charAt(i) > 0x7A) {
                return true;
            }
        }
        return false;
    }

    private static byte convertBarcodeHeight(int barcodeHeight) {
        double inch = barcodeHeight / 25.4;
        double pixelRatio = 180 * inch;
        return (byte) (int) pixelRatio;
    }

    public static byte[] convertToCode128SetAHex(String input) {
        Map<Character, Byte> charToHexMap = new HashMap<>();
        charToHexMap.put(' ', (byte) 0x20); // ' '
        charToHexMap.put('!', (byte) 0x21); // '!'
        charToHexMap.put('"', (byte) 0x22); // '"'
        charToHexMap.put('#', (byte) 0x23); // '#'
        charToHexMap.put('$', (byte) 0x24); // '$'
        charToHexMap.put('%', (byte) 0x25); // '%'
        charToHexMap.put('&', (byte) 0x26); // '&'
        charToHexMap.put('\'', (byte) 0x27); // '''
        charToHexMap.put('(', (byte) 0x28); // '('
        charToHexMap.put(')', (byte) 0x29); // ')'
        charToHexMap.put('*', (byte) 0x2A); // '*'
        charToHexMap.put('+', (byte) 0x2B); // '+'
        charToHexMap.put(',', (byte) 0x2C); // ','
        charToHexMap.put('-', (byte) 0x2D); // '-'
        charToHexMap.put('.', (byte) 0x2E); // '.'
        charToHexMap.put('/', (byte) 0x2F); // '/'
        charToHexMap.put('0', (byte) 0x30); // '0'
        charToHexMap.put('1', (byte) 0x31); // '1'
        charToHexMap.put('2', (byte) 0x32); // '2'
        charToHexMap.put('3', (byte) 0x33); // '3'
        charToHexMap.put('4', (byte) 0x34); // '4'
        charToHexMap.put('5', (byte) 0x35); // '5'
        charToHexMap.put('6', (byte) 0x36); // '6'
        charToHexMap.put('7', (byte) 0x37); // '7'
        charToHexMap.put('8', (byte) 0x38); // '8'
        charToHexMap.put('9', (byte) 0x39); // '9'
        charToHexMap.put(':', (byte) 0x3A); // ':'
        charToHexMap.put(';', (byte) 0x3B); // ';'
        charToHexMap.put('<', (byte) 0x3C); // '<'
        charToHexMap.put('=', (byte) 0x3D); // '='
        charToHexMap.put('>', (byte) 0x3E); // '>'
        charToHexMap.put('?', (byte) 0x3F); // '?'
        charToHexMap.put('A', (byte) 0x41); // 'A'
        charToHexMap.put('B', (byte) 0x42); // 'B'
        charToHexMap.put('C', (byte) 0x43); // 'C'
        charToHexMap.put('D', (byte) 0x44); // 'D'
        charToHexMap.put('E', (byte) 0x45); // 'E'
        charToHexMap.put('F', (byte) 0x46); // 'F'
        charToHexMap.put('G', (byte) 0x47); // 'G'
        charToHexMap.put('H', (byte) 0x48); // 'H'
        charToHexMap.put('I', (byte) 0x49); // 'I'
        charToHexMap.put('J', (byte) 0x4A); // 'J'
        charToHexMap.put('K', (byte) 0x4B); // 'K'
        charToHexMap.put('L', (byte) 0x4C); // 'L'
        charToHexMap.put('M', (byte) 0x4D); // 'M'
        charToHexMap.put('N', (byte) 0x4E); // 'N'
        charToHexMap.put('O', (byte) 0x4F); // 'O'
        charToHexMap.put('P', (byte) 0x50); // 'P'
        charToHexMap.put('Q', (byte) 0x51); // 'Q'
        charToHexMap.put('R', (byte) 0x52); // 'R'
        charToHexMap.put('S', (byte) 0x53); // 'S'
        charToHexMap.put('T', (byte) 0x54); // 'T'
        charToHexMap.put('U', (byte) 0x55); // 'U'
        charToHexMap.put('V', (byte) 0x56); // 'V'
        charToHexMap.put('W', (byte) 0x57); // 'W'
        charToHexMap.put('X', (byte) 0x58); // 'X'
        charToHexMap.put('Y', (byte) 0x59); // 'Y'
        charToHexMap.put('Z', (byte) 0x5A); // 'Z'
        charToHexMap.put('[', (byte) 0x5B); // '['
        charToHexMap.put('\\', (byte) 0x5C); // '\\'
        charToHexMap.put(']', (byte) 0x5D); // ']'
        charToHexMap.put('^', (byte) 0x5E); // '^'
        charToHexMap.put('_', (byte) 0x5F); // '_'
        charToHexMap.put('`', (byte) 0x60); // '`'
        charToHexMap.put('a', (byte) 0x61); // 'a'
        charToHexMap.put('b', (byte) 0x62); // 'b'
        charToHexMap.put('c', (byte) 0x63); // 'c'
        charToHexMap.put('d', (byte) 0x64); // 'd'
        charToHexMap.put('e', (byte) 0x65); // 'e'
        charToHexMap.put('f', (byte) 0x66); // 'f'
        charToHexMap.put('g', (byte) 0x67); // 'g'
        charToHexMap.put('h', (byte) 0x68); // 'h'
        charToHexMap.put('i', (byte) 0x69); // 'i'
        charToHexMap.put('j', (byte) 0x6A); // 'j'
        charToHexMap.put('k', (byte) 0x6B); // 'k'
        charToHexMap.put('l', (byte) 0x6C); // 'l'
        charToHexMap.put('m', (byte) 0x6D); // 'm'
        charToHexMap.put('n', (byte) 0x6E); // 'n'
        charToHexMap.put('o', (byte) 0x6F); // 'o'
        charToHexMap.put('p', (byte) 0x70); // 'p'
        charToHexMap.put('q', (byte) 0x71); // 'q'
        charToHexMap.put('r', (byte) 0x72); // 'r'
        charToHexMap.put('s', (byte) 0x73); // 's'
        charToHexMap.put('t', (byte) 0x74); // 't'
        charToHexMap.put('u', (byte) 0x75); // 'u'
        charToHexMap.put('v', (byte) 0x76); // 'v'
        charToHexMap.put('w', (byte) 0x77); // 'w'
        charToHexMap.put('x', (byte) 0x78); // 'x'
        charToHexMap.put('y', (byte) 0x79); // 'y'
        charToHexMap.put('z', (byte) 0x7A); // 'z'


        byte[] hexCodes = new byte[input.length()];

        for (int i = 0; i < input.length(); i++) {
            Character c = input.charAt(i);
            Byte hexCode = charToHexMap.get(c);
            if (hexCode == null) {
                throw new IllegalArgumentException("Invalid character: " + c);
            }
            hexCodes[i] = hexCode;
        }

        return hexCodes;
    }


}