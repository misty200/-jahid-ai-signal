import os
import requests
import pandas as pd
from telegram import Bot

TOKEN = os.getenv("TELEGRAM_BOT_TOKEN")
CHAT_ID = os.getenv("TELEGRAM_CHAT_ID")

bot = Bot(token=TOKEN)

PAIRS = {
    "EURUSD": "EURUSD=X",
    "GBPUSD": "GBPUSD=X",
    "USDJPY": "JPY=X",
    "AUDUSD": "AUDUSD=X"
}

def get_signal(symbol):
    url = f"https://query1.finance.yahoo.com/v8/finance/chart/{symbol}?range=5d&interval=15m"
    data = requests.get(url, timeout=15).json()
    candles = data["chart"]["result"][0]["indicators"]["quote"][0]
    close = pd.Series(candles["close"]).dropna()

    if len(close) < 30:
        return "NO TRADE"

    ema9 = close.ewm(span=9).mean()
    ema21 = close.ewm(span=21).mean()

    delta = close.diff()
    gain = delta.clip(lower=0).ewm(alpha=1/14).mean()
    loss = (-delta.clip(upper=0)).ewm(alpha=1/14).mean()
    rsi = 100 - (100 / (1 + gain / loss))

    if ema9.iloc[-1] > ema21.iloc[-1] and 50 < rsi.iloc[-1] < 70:
        return "BUY"
    if ema9.iloc[-1] < ema21.iloc[-1] and 30 < rsi.iloc[-1] < 50:
        return "SELL"
    return "NO TRADE"

def main():
    message = "📊 JAHID AI SIGNAL BOT\n\n"
    for pair, symbol in PAIRS.items():
        try:
            signal = get_signal(symbol)
        except Exception:
            signal = "DATA ERROR"
        message += f"{pair}: {signal}\n"

    message += "\n⚠️ Demo signals only. No profit guarantee."
    bot.send_message(chat_id=CHAT_ID, text=message)

if __name__ == "__main__":
    main()
