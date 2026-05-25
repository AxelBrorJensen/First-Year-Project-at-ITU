package dk.itu.Benchmarking;

import java.util.Locale;

public class Benchmark {

    public interface IntToDoubleFunction{
        double applyAsDouble(int i);
    }
    public static double Mark7(String msg, IntToDoubleFunction f) {
        int n = 10, count = 1, totalCount = 0;
        double dummy = 0.0, runningTime = 0.0, st = 0.0, sst = 0.0;

        do {
            count *= 2;
            st = sst = 0.0;
            for (int j = 0; j < n; j++){
                Timer t = new Timer();
                for (int i = 0; i < count; i++){
                    dummy += f.applyAsDouble(i);
                }
                runningTime = t.check();
                double time = runningTime * 1e9 / count;
                st += time;
                sst += time * time;
                totalCount += count;
            }
            double mean = st/n, sdev = Math.sqrt((sst - mean*mean*n) / (n-1));
            System.out.printf(Locale.US, "%s;%.1f;%.2f;%d%n", msg, mean, sdev, count);
        }
        while (runningTime < 0.25 && count < Integer.MAX_VALUE/2);
        double mean = st/n, sdev = Math.sqrt((sst - mean*mean*n) / (n-1));
        System.out.printf(Locale.US, "%s;%.1f;%.2f;%d%n", msg, mean, sdev, count);
        return dummy / totalCount;
    }
    static double multiply(int i){
        double x = 1.1 * (double) (i & 0xFF);
        return x*x*x*x*x*x*x*x*x*x*x*x*x*x*x*x*x*x*x*x;
    }
}
