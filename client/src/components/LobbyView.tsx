import { FormEvent, useState } from 'react';
import './Panel.css';

export type LobbyTable = {
  id: number;
  name: string;
  maxPlayers: number;
  status: string;
  playerCount: number;
};

type Props = {
  tables: LobbyTable[];
  username: string;
  onRefresh: () => Promise<void>;
  onCreateTable: (name: string, maxPlayers: number) => Promise<void>;
  onJoinTable: (tableId: number) => Promise<void>;
};

const LobbyView = ({ tables, username, onRefresh, onCreateTable, onJoinTable }: Props) => {
  const [name, setName] = useState('Sala rapida');
  const [maxPlayers, setMaxPlayers] = useState(4);

  const create = async (evt: FormEvent) => {
    evt.preventDefault();
    await onCreateTable(name, maxPlayers);
  };

  return (
    <div className="panel">
      <h2>Bine ai venit, {username}</h2>
      <button onClick={onRefresh}>Actualizează mesele</button>
      <section>
        {tables.map((table) => (
          <article key={table.id}>
            <header>
              <strong>{table.name}</strong>
            </header>
            <p>
              {table.status} · {table.playerCount}/{table.maxPlayers} jucători
            </p>
            <button onClick={() => onJoinTable(table.id)}>Intră</button>
          </article>
        ))}
      </section>
      <form onSubmit={create}>
        <h3>Creează masă</h3>
        <input value={name} onChange={(e) => setName(e.target.value)} required />
        <input
          type="number"
          min={2}
          max={7}
          value={maxPlayers}
          onChange={(e) => setMaxPlayers(Number(e.target.value))}
          required
        />
        <button type="submit">Creează</button>
      </form>
    </div>
  );
};

export default LobbyView;
