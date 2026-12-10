import os
import requests
import pandas as pd

TOKEN = os.environ["TELEGRAM_BOT_TOKEN"]
CHAT_ID = os.environ["TELEGRAM_CHAT_ID"]

PAIRS = {
    "EURUSD": "EURUSD=X",
    "GBPUSD": "GBPUSD=X",
    "USDJPY": "JPY=X",
    "AUDUSD": "AUDUSD=X"
}

def get_signal(symbol):
    url = f"https://query1.finance.yahoo.com/v8/finance/chart/{symbol}?range=5d&interval=15m"
    response = requests.get(url, timeout=20)
    response.raise_for_status()

    result = response.json()["chart"]["result"][0]
    close = pd.Series(result["indicators"]["quote"][0]["close"]).dropna()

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
    elif ema9.iloc[-1] < ema21.iloc[-1] and 30 < rsi.iloc[-1] < 50:
        return "SELL"
    return "NO TRADE"

def main():
    message = "📊 JAHID AI SIGNAL BOT\n\n"

    for pair, symbol in PAIRS.items():
        try:
            signal = get_signal(symbol)
        except Exception as error:
            signal = "DATA ERROR"
        message += f"{pair}: {signal}\n"

    message += "\n⚠️ Demo signals only. No guaranteed profit."

    requests.post(
        f"https://api.telegram.org/bot{TOKEN}/sendMessage",
        data={"chat_id": CHAT_ID, "text": message},
        timeout=20
    ).raise_for_status()

if __name__ == "__main__":
    main()
