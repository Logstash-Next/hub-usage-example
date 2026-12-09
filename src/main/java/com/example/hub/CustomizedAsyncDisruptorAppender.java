package com.example.hub;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.slf4j.MDC;

import ch.qos.logback.classic.spi.ILoggingEvent;
import io.micrometer.common.util.StringUtils;
import net.logstash.logback.appender.DelegatingAsyncDisruptorAppender;
import net.logstash.logback.appender.listener.AppenderListener;

public class CustomizedAsyncDisruptorAppender extends DelegatingAsyncDisruptorAppender<ILoggingEvent,AppenderListener<ILoggingEvent>>{

    private boolean includeCallerData;
    private static final String PID =Long.toString(ProcessHandle.current().pid());
    private static final String SOURCE_HOST = resolveHostName();

    @Override
    protected void prepareForDeferredProcessing(final ILoggingEvent eventObject){
        if(StringUtils.isEmpty(MDC.get("PID"))){
            //MDC.put("transactionId", "XXX-XXX-XXX");
            MDC.put("PID", PID);
            MDC.put("source_host", SOURCE_HOST);
            
        }
        super.prepareForDeferredProcessing(eventObject);
        if(includeCallerData){
            eventObject.getCallerData();
        }
    }

    private static String resolveHostName() {
    try {
        return InetAddress.getLocalHost().getHostName();
    } catch (UnknownHostException e) {
        return "unknown";
    }
}

    public boolean isIncludeCallerData(){
        return includeCallerData;
    }

    public void setIncludeCallerData(boolean includeCallerData){
        this.includeCallerData = includeCallerData;
    }
    
}
