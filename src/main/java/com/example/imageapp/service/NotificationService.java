package com.example.imageapp.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.SubscribeRequest;
import software.amazon.awssdk.services.sns.model.ListSubscriptionsByTopicRequest;
import software.amazon.awssdk.services.sns.model.UnsubscribeRequest;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sns.model.PublishRequest;

@Service
public class NotificationService {

    private final SnsClient snsClient;


    private final SqsClient sqsClient;

    @Value("${aws.sqs.queue.url}")
    private String queueUrl;

    @Value("${aws.sns.topic.arn}")
    private String topicArn;

    public NotificationService(SnsClient snsClient, SqsClient sqsClient) {
        this.snsClient = snsClient;
        this.sqsClient = sqsClient;
    }

    public void subscribeEmail(String email) {

        SubscribeRequest request = SubscribeRequest.builder()
                .topicArn(topicArn)
                .protocol("email")
                .endpoint(email)
                .build();

        snsClient.subscribe(request);
    }
    public void unsubscribeEmail(String email) {

        var request = ListSubscriptionsByTopicRequest.builder()
                .topicArn(topicArn)
                .build();

        snsClient.listSubscriptionsByTopicPaginator(request)
                .subscriptions()
                .stream()
                .filter(sub -> email.equalsIgnoreCase(sub.endpoint()))
                .findFirst()
                .ifPresent(sub -> {
                    UnsubscribeRequest unsubscribeRequest =
                            UnsubscribeRequest.builder()
                                    .subscriptionArn(sub.subscriptionArn())
                                    .build();
                    snsClient.unsubscribe(unsubscribeRequest);
                });
    }
    public void sendImageUploadEvent(String imageName,
                                     String extension,
                                     long size) {

        String message = String.format(
                "Image uploaded -> name=%s, type=%s, size=%d KB",
                imageName, extension, size
        );

        SendMessageRequest request = SendMessageRequest.builder()
                .queueUrl(queueUrl)
                .messageBody(message)
                .build();

        sqsClient.sendMessage(request);
    }

    @Scheduled(fixedRate = 10000) // every 10 seconds
    public void processSqsMessages() {

        ReceiveMessageRequest receiveRequest = ReceiveMessageRequest.builder()
                .queueUrl(queueUrl)
                .maxNumberOfMessages(5)
                .build();

        var messages = sqsClient.receiveMessage(receiveRequest).messages();

        for (var msg : messages) {

            PublishRequest publishRequest = PublishRequest.builder()
                    .topicArn(topicArn)
                    .message(msg.body())
                    .build();

            snsClient.publish(publishRequest);

            DeleteMessageRequest deleteRequest = DeleteMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .receiptHandle(msg.receiptHandle())
                    .build();

            sqsClient.deleteMessage(deleteRequest);
        }
    }

}