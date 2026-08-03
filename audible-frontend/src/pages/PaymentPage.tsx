import type { FormEvent } from 'react';
import { useEffect, useState } from 'react';
import useAuth from '../hooks/useAuth';
import { listCards, payForCart } from '../services/paymentService';
import type { PaymentCard } from '../models/types';
import useAppSelector from '../hooks/useAppSelector';

const PaymentPage = () => {
  const { customer } = useAuth();
  const cart = useAppSelector((state) => state.cart.data);
  const [cards, setCards] = useState<PaymentCard[]>([]);
  const [selectedCard, setSelectedCard] = useState<string>();
  const [cvv, setCvv] = useState('');
  const [status, setStatus] = useState<'idle' | 'processing' | 'success' | 'error'>('idle');
  const [isAddingCard, setIsAddingCard] = useState(false);
  const [newCardNumber, setNewCardNumber] = useState('');
  const [newCardName, setNewCardName] = useState('');
  const [newCardExpiry, setNewCardExpiry] = useState('');
  const [newCardCvv, setNewCardCvv] = useState('');
  const [addCardStatus, setAddCardStatus] = useState<'idle' | 'processing' | 'error'>('idle');

  useEffect(() => {
    if (!customer) return;
    listCards(customer.id)
      .then(setCards)
      .catch(() => setCards([]));
  }, [customer]);

  const handleAddCard = async (e: FormEvent) => {
    e.preventDefault();
    if (!customer) return;

    setAddCardStatus('processing');
    try {
      // Simple logic to determine card type and masked PAN
      const last4 = newCardNumber.slice(-4);
      const maskedPan = `**** **** **** ${last4}`;
      const cardType = newCardNumber.startsWith('4') ? 'VISA' : 'MASTERCARD';

      const newCard = await import('../services/paymentService').then(s => s.addCard(customer.id, {
        id: 0, // Backend ignores this
        maskedPan,
        cardType: cardType as 'Credit' | 'Debit', // Casting for TS, backend treats as string
        expiresOn: newCardExpiry,
        holderName: newCardName,
        tokenizedNumber: '' // Backend generates this
      }));

      setCards([...cards, newCard]);
      setSelectedCard(newCard.tokenizedNumber);
      setIsAddingCard(false);
      setAddCardStatus('idle');
      // Reset form
      setNewCardNumber('');
      setNewCardName('');
      setNewCardExpiry('');
      setNewCardCvv('');
    } catch (err) {
      console.error(err);
      setAddCardStatus('error');
    }
  };

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    if (!customer || !cart || !selectedCard || status === 'processing' || status === 'success') return;

    setStatus('processing');
    try {
      const cvvNumber = parseInt(cvv, 10);
      if (isNaN(cvvNumber)) {
        setStatus('error');
        return;
      }

      await payForCart(customer.id, cart.total, {
        cardToken: selectedCard,
        amount: cart.total,
        cvv: cvvNumber
      });
      setStatus('success');
      // Don't reset status - keep it as 'success' to prevent re-submission
    } catch (err) {
      console.error(err);
      setStatus('error');
      // Allow retry on error by resetting after a delay
      setTimeout(() => setStatus('idle'), 3000);
    }
  };

  if (!customer || !cart) {
    return <p className="text-center text-slate-500">Add items to cart to proceed.</p>;
  }

  return (
    <div className="grid gap-8 lg:grid-cols-2">
      <div className="rounded-3xl bg-white p-8 shadow-xl">
        <h2 className="text-2xl font-semibold text-slate-900">Payment summary</h2>
        <ul className="mt-4 space-y-3 text-sm text-slate-600">
          {cart.items.map((item) => (
            <li key={item.id} className="flex justify-between">
              <span>{item.audiobook.title}</span>
              <span className="font-semibold text-slate-900">${item.priceSnapshot.toFixed(2)}</span>
            </li>
          ))}
        </ul>
        <div className="mt-6 flex items-center justify-between border-t border-slate-100 pt-4">
          <span className="text-lg text-slate-500">Total</span>
          <span className="text-3xl font-bold text-slate-900">${cart.total.toFixed(2)}</span>
        </div>
      </div>

      <div className="space-y-6 rounded-3xl bg-white p-8 shadow-xl">
        <h3 className="text-xl font-semibold text-slate-900">Choose a card</h3>

        {!isAddingCard ? (
          <>
            <div className="space-y-3">
              {cards.map((card) => (
                <label
                  key={card.id}
                  className={`flex cursor-pointer items-center justify-between rounded-2xl border px-4 py-3 ${selectedCard === card.maskedPan ? 'border-brand-500 bg-brand-50' : 'border-slate-200'}`}
                >
                  <div>
                    <p className="text-sm font-semibold text-slate-900">{card.cardType} • {card.maskedPan}</p>
                    <p className="text-xs text-slate-500">Expires {card.expiresOn}</p>
                  </div>
                  <input
                    type="radio"
                    name="card"
                    value={card.tokenizedNumber}
                    checked={selectedCard === card.tokenizedNumber}
                    onChange={(e) => setSelectedCard(e.target.value)}
                  />
                </label>
              ))}
            </div>
            <button
              onClick={() => setIsAddingCard(true)}
              className="w-full rounded-xl border-2 border-dashed border-slate-300 py-3 text-sm font-semibold text-slate-600 hover:border-brand-500 hover:text-brand-600"
            >
              + Add New Card
            </button>
          </>
        ) : (
          <form onSubmit={handleAddCard} className="space-y-4 rounded-xl border border-slate-200 p-4">
            <h4 className="font-semibold text-slate-900">Enter card details</h4>
            <div>
              <input
                type="text"
                placeholder="Card Number"
                value={newCardNumber}
                onChange={(e) => setNewCardNumber(e.target.value)}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                required
                maxLength={19}
              />
            </div>
            <div>
              <input
                type="text"
                placeholder="Cardholder Name"
                value={newCardName}
                onChange={(e) => setNewCardName(e.target.value)}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                required
              />
            </div>
            <div className="flex gap-3">
              <input
                type="date"
                placeholder="Expiry"
                value={newCardExpiry}
                onChange={(e) => setNewCardExpiry(e.target.value)}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                required
              />
              <input
                type="text"
                placeholder="CVV"
                value={newCardCvv}
                onChange={(e) => setNewCardCvv(e.target.value)}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                required
                maxLength={4}
              />
            </div>
            <div className="flex gap-3">
              <button
                type="submit"
                disabled={addCardStatus === 'processing'}
                className="flex-1 rounded-lg bg-brand-600 py-2 text-sm font-semibold text-white hover:bg-brand-500"
              >
                {addCardStatus === 'processing' ? 'Adding...' : 'Save Card'}
              </button>
              <button
                type="button"
                onClick={() => setIsAddingCard(false)}
                className="flex-1 rounded-lg border border-slate-300 py-2 text-sm font-semibold text-slate-600 hover:bg-slate-50"
              >
                Cancel
              </button>
            </div>
          </form>
        )}

        <form onSubmit={handleSubmit} className="space-y-6 border-t border-slate-100 pt-6">
          <div>
            <label className="text-sm font-medium text-slate-600">CVV for selected card</label>
            <input
              type="password"
              value={cvv}
              onChange={(e) => setCvv(e.target.value)}
              className="mt-2 w-full rounded-xl border border-slate-200 px-4 py-3 text-slate-700 focus:border-brand-500 focus:outline-none"
              required
              maxLength={4}
            />
          </div>
          <button
            type="submit"
            className="w-full rounded-xl bg-brand-600 py-3 font-semibold text-white hover:bg-brand-500 disabled:opacity-60 disabled:cursor-not-allowed"
            disabled={status === 'processing' || status === 'success' || !selectedCard}
          >
            {status === 'processing' ? 'Processing...' : status === 'success' ? 'Payment Complete' : 'Pay now'}
          </button>
          {status === 'success' && <p className="text-center text-sm text-brand-600">Payment successful!</p>}
          {status === 'error' && <p className="text-center text-sm text-red-500">Payment failed. Try again.</p>}
        </form>
      </div>
    </div>
  );
};

export default PaymentPage;

