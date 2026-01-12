import './Table.css';
import type { GameSnapshot } from '../App';
import { useEffect, useMemo, useState } from 'react';
import { getCardImage } from '../utils/cardImages';

const rankValues: Record<string, number> = {
  TWO: 2,
  THREE: 3,
  FOUR: 4,
  FIVE: 5,
  SIX: 6,
  SEVEN: 7,
  EIGHT: 8,
  NINE: 9,
  TEN: 10,
  JACK: 10,
  QUEEN: 10,
  KING: 10,
  ACE: 11
};

const calculateTotal = (cards: string[]) => {
  let sum = 0;
  let aceCount = 0;
  cards.forEach((card) => {
    const rank = card.split('_')[0];
    const value = rankValues[rank] ?? 0;
    sum += value;
    if (rank === 'ACE') {
      aceCount += 1;
    }
  });
  while (sum > 21 && aceCount > 0) {
    sum -= 10;
    aceCount -= 1;
  }
  return sum;
};

type Props = {
  snapshot: GameSnapshot | null;
  userId: number;
  onBet: (amount: number) => void;
  onAction: (action: string) => void;
  onLeave: () => void;
};

const actions = ['HIT', 'STAND', 'DOUBLE'];

const hexToRgba = (hex: string | undefined, alpha: number) => {
  if (!hex || !/^#?[0-9a-fA-F]{6}$/.test(hex)) {
    return `rgba(37, 49, 70, ${alpha})`;
  }
  const normalized = hex.startsWith('#') ? hex.substring(1) : hex;
  const r = parseInt(normalized.substring(0, 2), 16);
  const g = parseInt(normalized.substring(2, 4), 16);
  const b = parseInt(normalized.substring(4, 6), 16);
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
};

const TableView = ({ snapshot, userId, onBet, onAction, onLeave }: Props) => {
  const [amount, setAmount] = useState(20);
  const [countdown, setCountdown] = useState<number | null>(null);
  const dealer = snapshot?.dealerHand ?? [];
  const players = snapshot?.players ?? [];
  const dealerTotal = snapshot?.dealerValue ?? calculateTotal(dealer);

  const hero = useMemo(() => players.find((p) => p.userId === userId), [players, userId]);

  useEffect(() => {
    const target = snapshot?.nextRoundStart ?? null;
    if (target == null) {
      setCountdown(null);
      return;
    }
    const updateCountdown = () => {
      const remaining = target - Date.now();
      if (remaining <= 0) {
        setCountdown(0);
      } else {
        setCountdown(Math.ceil(remaining / 1000));
      }
    };
    updateCountdown();
    const interval = setInterval(updateCountdown, 1000);
    return () => clearInterval(interval);
  }, [snapshot?.nextRoundStart]);

  return (
    <div className="table">
      <header>
        <div>
          <h2>{snapshot?.tableName ?? 'În așteptare'}</h2>
          <p>Status: {snapshot?.status ?? 'WAITING'}</p>
        </div>
        <button onClick={onLeave}>Înapoi la lobby</button>
      </header>

      <section className="dealer">
        <h3>Dealer</h3>
        <div className="cards">
          {dealer.map((card, index) => {
            const image = getCardImage(card);
            const key = `${card}-${index}`;
            return image ? (
              <img key={key} src={image} alt={card} className="card-img" />
            ) : (
              <span key={key} className="card-label">
                {card}
              </span>
            );
          })}
        </div>
        <p className="hand-total">Sumă: {dealerTotal}</p>
        {countdown !== null && (
          <div className="round-timer">Următoarea rundă în {countdown}s</div>
        )}
      </section>

      {snapshot?.lastResult && (
        <div className="round-result">{snapshot.lastResult}</div>
      )}

      <section className="players">
        {players.map((player) => {
          const isHero = player.userId === userId;
          const baseColor = player.color ?? '#253146';
          const tint = hexToRgba(baseColor, 0.18);
          const glow = hexToRgba(baseColor, 0.35);
          return (
            <article
              key={player.userId}
              className={`${player.busted ? 'busted' : ''} ${isHero ? 'hero' : ''}`.trim()}
              style={{ borderColor: baseColor, background: tint, boxShadow: `0 10px 24px ${glow}` }}
            >
              <div className="player-header">
                <div>
                  <h4>{player.username}</h4>
                  <p className="player-meta">Pariu {player.bet} · Fise {player.chips}</p>
                </div>
                <span className="color-pill" style={{ backgroundColor: baseColor }} aria-hidden="true" />
              </div>
              <div className="cards" style={{ background: hexToRgba(baseColor, 0.12) }}>
              {player.cards.map((card, index) => {
                const image = getCardImage(card);
                const key = `${player.userId}-${card}-${index}`;
                return image ? (
                  <img key={key} src={image} alt={card} className="card-img" />
                ) : (
                  <span key={key} className="card-label">
                    {card}
                  </span>
                );
              })}
              </div>
              <p className="hand-total">Sumă: {player.total ?? calculateTotal(player.cards)}</p>
              <small className="player-status">{player.standing ? 'STAND' : player.busted ? 'BUST' : 'În joc'}</small>
            </article>
          );
        })}
      </section>

      <footer>
        <div>
          <label>
            Pariu
            <input type="number" min={10} step={10} value={amount} onChange={(e) => setAmount(Number(e.target.value))} />
          </label>
          <button onClick={() => onBet(amount)}>Plasează</button>
        </div>
        <div className="actions">
          {actions.map((action) => (
            <button key={action} onClick={() => onAction(action)} disabled={!hero}>
              {action}
            </button>
          ))}
        </div>
      </footer>
    </div>
  );
};

export default TableView;
