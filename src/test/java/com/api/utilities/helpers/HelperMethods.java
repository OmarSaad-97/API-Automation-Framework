package com.api.utilities.helpers;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class HelperMethods {

    private HelperMethods(){}

    public static String convertDateToLocalDateS(String date){
        //From Unix epoch to date
        long millis = Long.parseLong(date);
        //System.out.println(day);
        return Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }
    public static LocalDate convertDateToLocalDate(String date){
        //From Unix epoch to date
        long millis = Long.parseLong(date);
        //System.out.println(day);
        return Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate();
    }
}
