package com.tricosoft.replate;

import android.util.Base64;

import java.nio.charset.StandardCharsets;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class Mymethods {


    public static String mykey="";

    public static String encryptdata(String text) throws Exception {

        String passtext = text;
        byte[] bytetext = text.getBytes(StandardCharsets.UTF_8);

        String password = "1234567890123456";
        byte[] passwortbyte = password.getBytes(StandardCharsets.UTF_8);

        SecretKeySpec secretKeySpec = new SecretKeySpec(passwortbyte, "AES");
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
        byte[] sequrebytes = cipher.doFinal(bytetext);
        String encode = Base64.encodeToString(sequrebytes, Base64.DEFAULT);
        return encode;

    }



    }
