use dashmap::DashMap;
use tokio::sync::mpsc::Sender;
use uuid::Uuid;

pub type NotificationSender = Sender<String>;

pub struct ConnectionStore {
    map: DashMap<Uuid, (Uuid, Sender<String>)>,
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

    pub fn connect(&self, user_id: Uuid, conn_id: Uuid, sender: NotificationSender) {
        self.map.insert(user_id, (conn_id, sender));
    }

    pub fn disconnect_if_match(&self, user_id: &Uuid, conn_id: Uuid) {
        if let Some(lock) = self.map.get(user_id) {
            let (active_conn_id, _) = lock.value().to_owned();
            drop(lock);
            if active_conn_id == conn_id {
                self.map.remove(user_id);
            }
        }
    }

    pub async fn send_notification(&self, user_id: &Uuid, message: String) -> bool {
        if let Some(lock) = self.map.get(user_id) {
            let (conn_id, sender) = lock.value().to_owned();
            drop(lock);
            match sender.send(message).await {
                Ok(_) => true,
                Err(_) => {
                    self.disconnect_if_match(user_id, conn_id.to_owned());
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
