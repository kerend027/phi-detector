package com.example.phish.mail;

import com.example.phish.ml.Predictor;

import javax.mail.*;
import javax.mail.internet.MimeMultipart;
import java.io.IOException;
import java.util.Properties;
import java.util.Timer;
import java.util.TimerTask;

public class ImapFetcher {
    private final Predictor predictor;

    public ImapFetcher(Predictor predictor) {
        this.predictor = predictor;
    }

    public void start(String host, String user, String pass, int intervalSeconds) {
        Timer timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                try {
                    checkMail(host, user, pass);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, 0, intervalSeconds * 1000L);
    }

    private void checkMail(String host, String user, String pass) throws Exception {
        Properties props = new Properties();
        props.setProperty("mail.store.protocol", "imaps");
        Session session = Session.getInstance(props, null);
        Store store = session.getStore();
        store.connect(host, user, pass);
        Folder inbox = store.getFolder("INBOX");
        inbox.open(Folder.READ_ONLY);
        Message[] messages = inbox.getMessages();
        for (Message m : messages) {
            String subject = m.getSubject();
            String body = extractText(m);
            double prob = predictor.predictProb(subject, body);
            System.out.println("Email: " + subject + " -> phish_prob=" + prob);
        }
        inbox.close(false);
        store.close();
    }

    private String extractText(Message message) throws MessagingException, IOException {
        if (message.isMimeType("text/*")) {
            return (String) message.getContent();
        }
        if (message.isMimeType("multipart/*")) {
            MimeMultipart mp = (MimeMultipart) message.getContent();
            for (int i = 0; i < mp.getCount(); i++) {
                BodyPart bp = mp.getBodyPart(i);
                if (bp.isMimeType("text/*")) return (String) bp.getContent();
            }
        }
        return "";
    }
}
