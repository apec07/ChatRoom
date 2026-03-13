create table if not exists chat_room (
  id uuid primary key,
  type text not null,
  name text null,
  created_at timestamptz not null
);

create table if not exists chat_room_member (
  room_id uuid not null references chat_room(id) on delete cascade,
  user_id uuid not null,
  role text not null,
  joined_at timestamptz not null,
  last_read_message_id uuid null,
  primary key (room_id, user_id)
);

create index if not exists idx_chat_room_member_user on chat_room_member(user_id, room_id);

create table if not exists chat_message (
  id uuid primary key,
  room_id uuid not null references chat_room(id) on delete cascade,
  sender_id uuid not null,
  content text not null,
  content_type text not null,
  created_at timestamptz not null
);

create index if not exists idx_chat_message_room_created on chat_message(room_id, created_at, id);
