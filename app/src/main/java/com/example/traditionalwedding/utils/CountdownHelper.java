package com.example.traditionalwedding.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

public class CountdownHelper {

    public static long calculateDays(String weddingDate){

        try{
            SimpleDateFormat sdf =
                    new SimpleDateFormat("yyyy-MM-dd");

            Date future = sdf.parse(weddingDate);

            Date current = new Date();

            long diff = future.getTime() - current.getTime();

            return diff/(1000*60*60*24);

        }catch (Exception e){
            e.printStackTrace();
        }

        return 0;
    }
}