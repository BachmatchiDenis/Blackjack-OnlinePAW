const modules = import.meta.glob('../assets/cards/*.{png,svg,jpg,jpeg,webp}', {
  eager: true
}) as Record<string, { default: string }>;

const cardImages: Record<string, string> = {};

Object.entries(modules).forEach(([path, mod]) => {
  const fileName = path.split('/').pop() ?? '';
  const key = fileName.replace(/\.[^.]+$/, '').toLowerCase();
  cardImages[key] = mod.default;
});

const rankMap: Record<string, string> = {
  ACE: 'a',
  KING: 'k',
  QUEEN: 'q',
  JACK: 'j',
  TEN: '10',
  NINE: '9',
  EIGHT: '8',
  SEVEN: '7',
  SIX: '6',
  FIVE: '5',
  FOUR: '4',
  THREE: '3',
  TWO: '2'
};

const suitMap: Record<string, string> = {
  SPADES: 'spades',
  HEARTS: 'hearts',
  CLUBS: 'clubs',
  DIAMONDS: 'diamonds'
};

const normalizeCardCode = (code: string): string => {
  const [rankRaw, suitRaw] = code.split('_');
  if (!rankRaw || !suitRaw) {
    return code.toLowerCase();
  }
  const rank = rankMap[rankRaw as keyof typeof rankMap] ?? rankRaw.toLowerCase();
  const suit = suitMap[suitRaw as keyof typeof suitMap] ?? suitRaw.toLowerCase();
  return `${suit}_${rank}`;
};

export const getCardImage = (code: string): string => {
  const normalized = normalizeCardCode(code);
  return cardImages[normalized] ?? cardImages['back_light'] ?? '';
};

export const listAvailableCardCodes = (): string[] => Object.keys(cardImages);
