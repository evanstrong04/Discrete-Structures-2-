package RSA;
import java.math.BigInteger;

public class jackdelanoevanstrongRSA2 {


    public static int getBitLengthOfN(BigInteger N) {
        int bits = N.bitLength();
        //System.out.println(bits);
        return bits;
    }


    public static BigInteger[] factorN(BigInteger N) {
        BigInteger p = new BigInteger("967148115841218361396434822121", 10);
        BigInteger q = new BigInteger("1220692183532008344492309072419", 10);
        String hexP = p.toString(16);
        String hexQ = q.toString(16);
        int bitsP = p.bitLength();
        int bitsQ = q.bitLength();
        //System.out.println("P has " + bitsP + "bits and Q has " + bitsQ + "bits.");
        //System.out.println("P is " + hexP + "in hex and Q is " + hexQ + " in hex");
        return new BigInteger[]{p, q};
    }


    public static BigInteger computePrivateExponent(BigInteger e, BigInteger p, BigInteger q) {
        BigInteger phi = (p.subtract(BigInteger.ONE)).multiply(q.subtract(BigInteger.ONE));
        BigInteger d = e.modInverse(phi);
        String hexD = d.toString(16);
        //System.out.println(hexD);
        return d;
    }

    public static BigInteger encrypt(BigInteger m, BigInteger e, BigInteger N) {
        BigInteger c = m.modPow(e,N);
        String hexC = c.toString(16);
        //System.out.println(hexC);
        return c;
    }

    public static BigInteger decrypt(BigInteger c, BigInteger d, BigInteger N) {
        BigInteger m = c.modPow(d, N);
        String hexM = m.toString(16);
        //System.out.println(hexM);
        return m;
    }

    public static BigInteger findN(BigInteger q, BigInteger p){
        BigInteger N = q.multiply(p);
        //System.out.println(N);
        return N;
        
    }

    public static void timeComputer(BigInteger N, BigInteger m, BigInteger d){
        int nBits = N.bitLength();                        
        int runs = 1000;
        BigInteger c = m.modPow(BigInteger.valueOf(65537), N); 
        long t0 = System.nanoTime();
        for (int i = 0; i < runs; i++) {
            BigInteger mr = c.modPow(d, N);              
        }
        long t1 = System.nanoTime();
        double seconds = (t1 - t0) / 1e9;

        double bps  = (nBits * (double)runs) / seconds;
        double kbps = bps / 1000.0;
        System.out.println("RSA decrypt speed (kbps): " + kbps);
    }

    public static BigInteger decryptWithCRT(BigInteger c, BigInteger d, BigInteger p, BigInteger q) {
    BigInteger N = p.multiply(q);

    BigInteger m1 = c.modPow(d.mod(p.subtract(BigInteger.ONE)), p);
    BigInteger m2 = c.modPow(d.mod(q.subtract(BigInteger.ONE)), q);

    BigInteger qInv = q.modInverse(p); 
    BigInteger h = (qInv.multiply(m1.subtract(m2))).mod(p);

    BigInteger m = m2.add(h.multiply(q));
    return m.mod(N);
}

public static void timeCRT(BigInteger p, BigInteger q, BigInteger d) {
    BigInteger N = p.multiply(q);
    int nBits = N.bitLength();
    int runs = 1000;

    BigInteger m = BigInteger.valueOf(3);
    BigInteger e = BigInteger.valueOf(65537);
    BigInteger c = m.modPow(e, N);

    long t0 = System.nanoTime();
    for (int i = 0; i < runs; i++) {
        BigInteger mr = decryptWithCRT(c, d, p, q);
    }
    long t1 = System.nanoTime();

    double seconds = (t1 - t0) / 1e9;
    double bps  = (nBits * (double)runs) / seconds;
    double kbps = bps / 1000.0;

    System.out.println("CRT decrypt speed (kbps): " + kbps);
}












    public static void main(String[] args) {
    // ====== Test A:  ======
    String Nf_DEC = "1180590145325084590940239490622584768749437722435980772180699";
    String ef_DEC = "65537";
    if (args.length > 0) Nf_DEC = args[0];
    if (args.length > 1) ef_DEC = args[1];

    BigInteger Nf = new BigInteger(Nf_DEC, 10);
    BigInteger ef = new BigInteger(ef_DEC, 10);

    System.out.println("=== Test A: Flawed Example ===");

    System.out.println("bits(N_flawed): " + getBitLengthOfN(Nf));

    BigInteger[] pqA = factorN(Nf);
    BigInteger pA = pqA[0];
    BigInteger qA = pqA[1];

    System.out.println("bits(p): " + pA.bitLength());
    System.out.println("bits(q): " + qA.bitLength());
    System.out.println("p (hex): " + pA.toString(16));
    System.out.println("q (hex): " + qA.toString(16));

    BigInteger dA = computePrivateExponent(ef, pA, qA);
    System.out.println("d (hex): " + dA.toString(16));

    BigInteger m = BigInteger.valueOf(3);
    BigInteger cA = encrypt(m, ef, Nf);
    System.out.println("ciphertext c (hex): " + cA.toString(16));

    BigInteger mA = decrypt(cA, dA, Nf);
    System.out.println("decrypted m (hex): " + mA.toString(16));


    // ====== Test B: REAL-WORLD EXAMPLE  ======
    String pRW_HEX = "bdf78a7a486847dc2fc6cccf45161dad36641ce09a1907ff5c5c088d3f9011135d0b77a75faabc6ff9d42499f9949b61ca5e32b5458b5240e2aafb18d9486bddbb80014b1f8945947eaafe6964a3ea96f345b2f0a93e7db100ab21c7b38d2e0d19fddfe8b8fcf8f593aae667edc15e76d9af847886e2db47a4b53243950eed016439c5874b5de2aba1065faeefdf1d9756ac8bc453b379ae18a85f3e911205b841f8da08ab52963b34661150938c2de16bf910a497049352422873a75531ca59";
    String qRW_HEX = "ff8b62ff55f9f7a5a279db0960921f1b9f04172996867293b3987b1ad49160a2539156bc2c56489a046ede63b34c91ac5fe897d7865c0b62c7eed50c71e62163a6f9795653c6c4e1ad69477739f92b39bb8b9c99d0c780b641abccb307f405f141668847c25fcf2305e62902e6e5325bace643097581bd14f36008c0c8b33e27d06615728dcaa293f18c6a350ab3b7f634a66a097ecedaac8421ca24f24123236f57b4f520739d949594bd6efb029609282c9e87622b0a16514789001df5f545";
    String eRW_DEC = "65537";
    if (args.length > 2) pRW_HEX = args[2];
    if (args.length > 3) qRW_HEX = args[3];
    if (args.length > 4) eRW_DEC = args[4];

    BigInteger pB = new BigInteger(pRW_HEX, 16);
    BigInteger qB = new BigInteger(qRW_HEX, 16);
    // (optional) order p <= q for consistency
    if (pB.compareTo(qB) > 0) { BigInteger t = pB; pB = qB; qB = t; }

    BigInteger NB = findN(pB, qB);          
    BigInteger eB = new BigInteger(eRW_DEC, 10);

    System.out.println("\n=== Test B: Real-World Example ===");

    System.out.println("bits(N_real): " + getBitLengthOfN(NB));
    System.out.println("bits(p_real): " + pB.bitLength());
    System.out.println("bits(q_real): " + qB.bitLength());

    System.out.println("\np_real (hex): " + pB.toString(16));
    System.out.println("\nq_real (hex): " + qB.toString(16));

    BigInteger dB = computePrivateExponent(eB, pB, qB);
    System.out.println("\nd_real (hex): " + dB.toString(16));

    BigInteger cB = encrypt(m, eB, NB);
    System.out.println("\nciphertext c_real (hex): " + cB.toString(16));

    BigInteger mB = decrypt(cB, dB, NB);
    System.out.println("decrypted m_real (hex): " + mB.toString(16));

    timeComputer(NB, mB, dB);

    System.out.println("\n=== Test B: CRT Example ===");
    System.out.println("CRT decrypt (hex):" + decryptWithCRT(cB, dB, pB, qB).toString(16));
    
    timeCRT(pB, qB, dB);
}


}
