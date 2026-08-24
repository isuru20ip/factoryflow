interface Props {
  amountMinor: number;
  currency: string;
  className?: string;
}

export function AmountDisplay({ amountMinor, currency, className }: Props) {
  const formatted = (amountMinor / 100).toLocaleString('en-US', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });
  return (
    <span className={className}>
      {currency} {formatted}
    </span>
  );
}
