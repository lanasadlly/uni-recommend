import React from 'react';

const MultiSelect = ({
  options = [],
  field,
  placeholder,
  disabled,
  isCity = false,
  cityInput,
  onCityInputChange,
  onSelectChange,
  onRemoveItem,
  selectedItems = []
}) => {
  const handleChange = e => {
    const id = e.target.value;
    if (!id) return;
    const opt = options.find(o => String(o.id) === id);
    if (opt) {
      const isAlreadySelected = selectedItems.some(item =>
        typeof item === 'object' ? item.id === opt.id : item === opt.name
      );
      if (!isAlreadySelected) {
        onSelectChange(opt, field);
      }
    }
    e.target.value = "";
  };

  return (
    <div className="multi-select">
      {isCity && (
        <>
          <input
            type="text"
            value={cityInput}
            onChange={onCityInputChange}
            placeholder="Начните вводить город"
            disabled={disabled}
            className="city-input"
          />
          {options.length > 0 && (
            <select onChange={handleChange} defaultValue="" disabled={disabled}>
              <option value="" disabled>Выберите город</option>
              {options.map(o => (
                <option key={o.id} value={o.id}>{o.name}</option>
              ))}
            </select>
          )}
        </>
      )}
      {!isCity && (
        <select onChange={handleChange} defaultValue="" disabled={disabled}>
          <option value="" disabled>{placeholder}</option>
          {options.map(o => (
            <option key={o.id} value={o.id}>{o.name}</option>
          ))}
        </select>
      )}
      <div className="selected-items">
        {selectedItems.map((i, idx) => {
          const label = (typeof i === 'string' ? i : i.name);
          const key = (typeof i === 'string' ? `str-${i}-${idx}` : i.id);
          return (
            <span key={key} className="selected-item">
              {label}
              {!disabled && (
                <button
                  type="button"
                  onClick={() => onRemoveItem(i, field)}
                  className="remove-item"
                  aria-label={`Удалить ${label}`}
                >
                  ×
                </button>
              )}
            </span>
          );
        })}
      </div>
    </div>
  );
};

export default MultiSelect;
