use dashmap::DashMap;
use tokio::sync::mpsc::Sender;
use uuid::Uuid;

pub type NotificationSender = Sender<String>;

pub struct ConnectionStore {
    pub map: DashMap<Uuid, NotificationSender>,
}

impl ConnectionStore {
    pub fn new() -> Self {
        Self {
            map: DashMap::new(),
        }
    }

    pub fn is_connected(&self, user_id: &Uuid) -> bool {
        self.map.contains_key(user_id)
    }

    pub fn connect(&self, user_id: Uuid, sender: NotificationSender) {
        self.map.insert(user_id, sender);
    }

    pub fn disconnect(&self, user_id: &Uuid) {
        self.map.remove(user_id);
    }

    pub async fn send_notification(&self, user_id: &Uuid, message: String) -> bool {
        if let Some(sender) = self.map.get(user_id) {
            match sender.send(message).await {
                Ok(_) => true,
                Err(_) => {
                    drop(sender);
                    self.disconnect(user_id);
                    false
                }
            }
        } else {
            false
        }
    }
}

impl Default for ConnectionStore {
    fn default() -> Self {
        Self::new()
    }
}
