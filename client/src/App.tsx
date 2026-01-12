import { useEffect, useMemo, useState } from 'react';
import axios from 'axios';
import { Client, IMessage } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import LoginPanel from './components/LoginPanel';
import LobbyView, { LobbyTable } from './components/LobbyView';
import TableView from './components/TableView';

export type User = { id: number; username: string; color: string };
export type GameSnapshot = {
  tableId: number;
  tableName: string;
  status: string;
  dealerHand: string[];
  dealerValue?: number;
  currentTurn: string | null;
  deckCount: number;
  nextRoundStart: number | null;
  lastResult?: string | null;
  players: Array<{
    userId: number;
    username: string;
    color: string;
    chips: number;
    bet: number;
    total?: number;
    cards: string[];
    standing: boolean;
    busted: boolean;
    canSplit: boolean;
    canDoubleDown: boolean;
  }>;
};

const App = () => {
  const [user, setUser] = useState<User | null>(null);
  const [tables, setTables] = useState<LobbyTable[]>([]);
  const [selectedTable, setSelectedTable] = useState<number | null>(null);
  const [snapshot, setSnapshot] = useState<GameSnapshot | null>(null);
  const stompClient = useMemo(() => new Client(), []);

  useEffect(() => {
    if (user) {
      loadTables();
    }
  }, [user]);

  useEffect(() => {
    if (!selectedTable) {
      return;
    }
    const wsHost = import.meta.env.VITE_WS_HOST ?? window.location.hostname;
    const wsPort = import.meta.env.VITE_WS_PORT ?? '8080';
    const wsProtocol = window.location.protocol === 'https:' ? 'https' : 'http';
    const wsUrl = import.meta.env.VITE_WS_URL ?? `${wsProtocol}://${wsHost}:${wsPort}/ws`;

    stompClient.configure({
      reconnectDelay: 4000,
      webSocketFactory: () => new SockJS(wsUrl),
      onConnect: () => {
        stompClient.subscribe(`/topic/table.${selectedTable}`, (message: IMessage) => {
          const payload: GameSnapshot = JSON.parse(message.body);
          setSnapshot(payload);
        });
      },
      onStompError: (frame) => {
        console.error('STOMP error', frame.headers['message']);
      }
    });
    stompClient.activate();
    return () => {
      stompClient.deactivate();
    };
  }, [selectedTable, stompClient]);

  const loadTables = async () => {
    try {
      const { data } = await axios.get<LobbyTable[]>('/api/lobbies');
      setTables(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error('Failed to load tables', error);
      setTables([]);
    }
  };

  const handleLogin = async (username: string, password: string, color: string) => {
    const { data } = await axios.post<User>('/api/auth/login', { username, password, color });
    setUser(data);
  };

  const handleCreateTable = async (name: string, maxPlayers: number) => {
    await axios.post('/api/lobbies', { name, maxPlayers });
    await loadTables();
  };

  const handleJoinTable = async (tableId: number) => {
    if (!user) return;
    const { data } = await axios.post<GameSnapshot>('/api/lobbies/join', { tableId, userId: user.id });
    setSnapshot(data);
    setSelectedTable(tableId);
  };

  const handleLeaveTable = async () => {
    if (!user || !selectedTable) {
      setSelectedTable(null);
      setSnapshot(null);
      await loadTables();
      return;
    }
    await axios.post('/api/lobbies/leave', { tableId: selectedTable, userId: user.id });
    setSelectedTable(null);
    setSnapshot(null);
    await loadTables();
  };

  const sendBet = (amount: number) => {
    if (!user || !selectedTable || !stompClient.connected) return;
    stompClient.publish({
      destination: '/app/table.bet',
      body: JSON.stringify({ tableId: selectedTable, userId: user.id, amount })
    });
  };

  const sendAction = (action: string) => {
    if (!user || !selectedTable || !stompClient.connected) return;
    stompClient.publish({
      destination: '/app/table.action',
      body: JSON.stringify({ tableId: selectedTable, userId: user.id, action })
    });
  };

  if (!user) {
    return <LoginPanel onLogin={handleLogin} />;
  }

  if (!selectedTable) {
    return (
      <LobbyView
        tables={tables}
        onRefresh={loadTables}
        onCreateTable={handleCreateTable}
        onJoinTable={handleJoinTable}
        username={user.username}
      />
    );
  }

  return (
    <TableView
      snapshot={snapshot}
      userId={user.id}
      onBet={sendBet}
      onAction={sendAction}
      onLeave={handleLeaveTable}
    />
  );
};

export default App;
