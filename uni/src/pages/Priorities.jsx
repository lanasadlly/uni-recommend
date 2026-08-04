import { useState, useEffect, useContext } from 'react';
import { AuthContext } from '../AuthContext';

const Priorities = () => {
  const { user, authFetch } = useContext(AuthContext);
  const [criteria, setCriteria] = useState([]);
  const [selectedValues, setSelectedValues] = useState({});
  const [saveSuccess, setSaveSuccess] = useState(false);

  const getIconForFeature = (name) => {
    const icons = {
      'рейтинг': '⭐',
      'стоимость обучения': '💰',
      'локация': '📍',
      'наличие общежитие': '🏠',
      'наличие ВУЦ': '🎖️',
      'стипендиальные программы': '🎓',
      'государственный вуз': '🏛️',
      'качество образования': '📚',
      'возможности трудоустройства выпускников': '💼',
      'наличие научных лабораторий и исследовательских центров': '🔬',
      'культурная жизнь университета': '🎭',
      'спортивная инфраструктур': '⚽'
    };
    return icons[name] || '❓';
  };

  const loadPriorities = async (criteriaWithIcons) => {
    try {
      const ratesResponse = await authFetch('/profile/rates');

      const allPairs = generatePairs(criteriaWithIcons);
      const defaultValues = Object.fromEntries(
        allPairs.map(pair => [pair.id, 3])
      );

      if (ratesResponse.status === 404) return defaultValues;
      if (!ratesResponse.ok) throw new Error('Ошибка загрузки приоритетов');

      const ratesData = await ratesResponse.json();
      const serverValues = {};

      const criteriaDict = Object.fromEntries(
        criteriaWithIcons.map(c => [c.name, c])
      );

      ratesData.pairFeatureRates.forEach(item => {
        const leftName = item.key.key;
        const rightName = item.key.value;

        if (criteriaDict[leftName] && criteriaDict[rightName]) {
          const [first, second] = [leftName, rightName].sort();
          const pairId = `${first}-${second}`;

          let convertedValue;
          if (leftName === first) {
            const invertedValue = 10 - item.value;
            convertedValue = Math.round((invertedValue + 1) / 2);
          } else {
            convertedValue = Math.round((item.value + 1) / 2);
          }

          serverValues[pairId] = convertedValue;
        }
      });

      return {
        ...defaultValues,
        ...serverValues
      };
    } catch (error) {
      console.error('Ошибка загрузки:', error);
      throw error;
    }
  };

  useEffect(() => {
    const loadData = async () => {
      try {

        const featuresResponse = await authFetch('/inp/features');
        if (!featuresResponse.ok) throw new Error('Ошибка загрузки критериев');

        const features = await featuresResponse.json();
        const criteriaWithIcons = features.map(item => ({
          ...item,
          icon: getIconForFeature(item.name)
        }));
        setCriteria(criteriaWithIcons);

        const priorities = await loadPriorities(criteriaWithIcons);
        setSelectedValues(priorities);
      } catch (err) {
        console.error(err);
      } finally {
      }
    };

    if (user) loadData();
  }, [authFetch, user]);

  const handleSelect = (pairId, value) => {
    setSelectedValues(prev => ({ ...prev, [pairId]: value }));
    setSaveSuccess(false);
  };

  const handleSave = async () => {
    try {

      const pairsToSend = generatePairs().map(pair => {
        const value = selectedValues[pair.id] || 3;

        const leftFirst = pair.left.id <= pair.right.id;

        return {
          key: {
            key: leftFirst ? pair.right.id : pair.left.id,
            value: leftFirst ? pair.left.id : pair.right.id
          },
          value: leftFirst ?
            value * 2 - 1 :
            10 - (value * 2 - 1)
        };
      });

      const payload = { pairFeatureRates: pairsToSend };

      let response = await authFetch('/profile/rates', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${user.token}`
        },
        body: JSON.stringify(payload)
      });

      if (response.status === 409) {
        response = await authFetch('/profile/rates', {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${user.token}`
          },
          body: JSON.stringify(payload)
        });
      }

      if (!response.ok) throw new Error('Ошибка сохранения');

      const updatedPriorities = await loadPriorities(criteria);
      setSelectedValues(updatedPriorities);

      alert('Приоритеты сохранены');
    } catch (err) {
      alert('Приоритеты НЕ сохранены');
      console.error('Ошибка сохранения:', err);
    } finally {
    }
  };

  const generatePairs = () => {
    const result = [];
    for (let i = 0; i < criteria.length; i++) {
      for (let j = i + 1; j < criteria.length; j++) {
        const [left, right] = [criteria[i], criteria[j]].sort((a, b) =>
          a.name.localeCompare(b.name));
        const pairId = `${left.name}-${right.name}`;
        result.push({
          id: pairId,
          left,
          right
        });
      }
    }
    return result;
  };

  return (
    <div className="priorities-container">
      <h1>Приоритеты</h1>

      {saveSuccess && <div className="success-message">Сохранено успешно!</div>}

      <div className="comparisons-list">
        {generatePairs().map(pair => (
          <div key={pair.id} className="comparison-item">
            <div className="comparison-container">
              <div className="criterion-card left-criterion">
                <div className="criterion-icon">{pair.left.icon}</div>
                <div className="criterion-name">{pair.left.name}</div>
              </div>

              <div className="rating-scale">
                {[1, 2, 3, 4, 5].map(value => (
                  <div
                    key={value}
                    className={`scale-point ${selectedValues[pair.id] === value ? 'selected' : ''}`}
                    onClick={() => handleSelect(pair.id, value)}
                  >
                    <div className="point-dot" style={{
                      width: `${10 + Math.abs(3 - value) * 3}px`,
                      height: `${10 + Math.abs(3 - value) * 3}px`
                    }} />
                    {value === 3 && <div className="scale-label">=</div>}
                  </div>
                ))}
              </div>

              <div className="criterion-card right-criterion">
                <div className="criterion-icon">{pair.right.icon}</div>
                <div className="criterion-name">{pair.right.name}</div>
              </div>
            </div>
          </div>
        ))}
      </div>

      <button
        className="save-button"
        onClick={handleSave}
      >
        Сохранить
      </button>
    </div>
  );
};

export default Priorities;
