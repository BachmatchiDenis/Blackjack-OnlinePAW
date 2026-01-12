import { FormEvent, useState } from 'react';
import './Panel.css';

type Props = {
  onLogin: (username: string, password: string, color: string) => Promise<void>;
};

const LoginPanel = ({ onLogin }: Props) => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [color, setColor] = useState('#02d37d');
  const [loading, setLoading] = useState(false);

  const submit = async (evt: FormEvent) => {
    evt.preventDefault();
    setLoading(true);
    try {
      await onLogin(username, password, color);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="panel">
      <h1>Blackjack Lobby</h1>
      <form onSubmit={submit}>
        <label>
          Username
          <input value={username} onChange={(e) => setUsername(e.target.value)} placeholder="ana" required />
        </label>
        <label>
          Password
          <input
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="••••"
            required
          />
        </label>
        <label className="color-row">
          Culoare
          <input type="color" value={color} onChange={(e) => setColor(e.target.value)} aria-label="Culoare jucător" />
        </label>
        <button type="submit" disabled={loading}>
          {loading ? 'Se conectează…' : 'Intră în lobby'}
        </button>
      </form>
    </div>
  );
};

export default LoginPanel;
