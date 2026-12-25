import java.io.*;
import java.util.zip.*;
public class MakeIcon {
    static byte[] chunk(String type, byte[] data) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        dos.writeInt(data.length);
        dos.writeBytes(type);
        dos.write(data);
        CRC32 crc = new CRC32();
        crc.update(type.getBytes("US-ASCII"));
        crc.update(data);
        dos.writeInt((int)crc.getValue());
        dos.flush();
        return baos.toByteArray();
    }
    public static void main(String[] args) throws Exception {
        int W=48,H=48;
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        for (int y=0;y<H;y++) {
            raw.write(0);
            for (int x=0;x<W;x++) {
                int r=78,g=192,b=202,a=255;
                if (y >= 38) { r=222; g=216; b=149; a=255; if (y < 42) { r=93; g=187; b=58; } }
                int dx = x - 22, dy = y - 20;
                if (dx*dx + dy*dy <= 10*10) { r=244; g=208; b=63; a=255; }
                if ((dx+1)*(dx+1) + (dy-3)*(dy-3) <= 6*6) { r=255; g=243; b=166; a=255; }
                if ((x-27)*(x-27) + (y-17)*(y-17) <= 3*3) { r=255; g=255; b=255; a=255; }
                if ((x-28)*(x-28) + (y-17)*(y-17) <= 1*1) { r=30; g=30; b=30; a=255; }
                if (x>=30 && x<=36 && Math.abs(y-22) <= (36-x)*0.4 + 1 && y>=20 && y<=25) { r=243; g=156; b=18; a=255; }
                if (x>=36 && x<=45 && y < 14) { r=115; g=191; b=46; a=255; }
                if (x>=35 && x<=46 && y>=12 && y<=16) { r=115; g=191; b=46; a=255; }
                if ((x==36 || x==45) && y < 14) { r=63; g=111; b=31; a=255; }
                raw.write(r); raw.write(g); raw.write(b); raw.write(a);
            }
        }
        ByteArrayOutputStream idat = new ByteArrayOutputStream();
        DeflaterOutputStream def = new DeflaterOutputStream(idat, new Deflater(9));
        def.write(raw.toByteArray());
        def.finish();
        def.close();
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        png.write(new byte[]{(byte)137,80,78,71,13,10,26,10});
        ByteArrayOutputStream ihdr = new ByteArrayOutputStream();
        DataOutputStream ih = new DataOutputStream(ihdr);
        ih.writeInt(W); ih.writeInt(H);
        ih.writeByte(8); ih.writeByte(6); ih.writeByte(0); ih.writeByte(0); ih.writeByte(0);
        ih.flush();
        png.write(chunk("IHDR", ihdr.toByteArray()));
        png.write(chunk("IDAT", idat.toByteArray()));
        png.write(chunk("IEND", new byte[0]));
        FileOutputStream fos = new FileOutputStream(args[0]);
        fos.write(png.toByteArray());
        fos.close();
        System.out.println("ok " + png.size());
    }
}
