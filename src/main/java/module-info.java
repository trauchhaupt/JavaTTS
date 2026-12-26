module de.vonrauchhaupt.javatts {
    requires com.fasterxml.jackson.annotation;
    requires jakarta.validation;
    requires java.desktop;
    requires java.net.http;
    requires org.apache.logging.log4j;
    requires org.apache.logging.log4j.core;
    requires tools.jackson.core;
    requires tools.jackson.databind;

    exports de.vonrauchhaupt.javatts;
    exports de.vonrauchhaupt.javatts.model;
    exports de.vonrauchhaupt.javatts.helper;
}