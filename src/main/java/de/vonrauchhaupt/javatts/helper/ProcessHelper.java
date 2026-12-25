package de.vonrauchhaupt.javatts.helper;

public class ProcessHelper {

    public static String toCommandLine(ProcessBuilder pb) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (String curCommandPart : pb.command()) {
            if (!first)
                sb.append(" ");
            first = false;
            if (curCommandPart.contains(" "))
                sb.append("\"");
            sb.append(curCommandPart);
            if (curCommandPart.contains(" "))
                sb.append("\"");
        }
        return sb.toString();
    }
}
