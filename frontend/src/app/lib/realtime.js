"use client";

import { Client } from "@stomp/stompjs";

let client = null;
let token = null;
let subCounter = 0;
const subscriptions = new Map();

export function connectRealtime(authToken) {
  token = authToken;

  if (!client) {
    client = new Client({
      brokerURL: "ws://localhost:8080/ws",
      reconnectDelay: 5000,
    });
  }

  client.configure({
    connectHeaders: token ? { Authorization: `Bearer ${token}` } : {},
    onConnect: () => {
      subscriptions.forEach(({ topic, callback, id }) => {
        client.subscribe(topic, onMessage(callback), { id });
      });
    },
  });

  client.activate();
}

export function disconnectRealtime() {
  subscriptions.clear();
  if (client) {
    client.deactivate();
    client = null;
  }
}

export function subscribe(topic, callback) {
  const id = `${topic}#${subCounter++}`;
  subscriptions.set(id, { topic, callback, id });

  if (client && client.connected) {
    client.subscribe(topic, onMessage(callback), { id });
  }

  return () => {
    if (subscriptions.delete(id) && client?.connected) {
      client.unsubscribe(id);
    }
  };
}

function onMessage(callback) {
  return (message) => {
    try {
      callback(JSON.parse(message.body));
    } catch (error) {
      console.log(error);
    }
  };
}