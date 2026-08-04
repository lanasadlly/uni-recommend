import { useState, useEffect } from 'react';
import { useAuth } from '../AuthContext';
import MultiSelect from '../components/MultiSelect';

const deepCopy = (obj) => {
  if (obj === null || typeof obj !== 'object') return obj;
  if (Array.isArray(obj)) return obj.map(item => deepCopy(item));
  const copy = {};
  for (const key in obj) {
    if (obj.hasOwnProperty(key)) {
      copy[key] = deepCopy(obj[key]);
    }
  }
  return copy;
};

const createEmptyProfile = () => ({
  hasMedal: false,
  needDormitory: false,
  needMtc: false,
  needState: false,
  needFree: false,
  maxBudget: 0,
  educationTypes: [],
  educationDegrees: [],
  exams: [],
  cities: [],
  educationRoutes: []
});

const validateExamScore = (value) => {
  if (value === '') return '';
  if (value === '0') return '';
  const num = parseInt(value);
  if (isNaN(num)) return '';
  if (num < 1) return 1;
  if (num > 100) return 100;
  return num;
};

const validateMaxBudget = (value) => {
  if (value === '') return '';
  const num = parseInt(value);
  if (isNaN(num)) return '';
  if (num < 0) return 0;
  if (num > 2147483647) return 2147483647;
  return num;
};

export default function Profile() {
  const [profileData, setProfileData] = useState(createEmptyProfile());
  const [isEditing, setIsEditing] = useState(false);
  const { authFetch } = useAuth();

  const [routeOptions, setRouteOptions] = useState([]);
  const [cityOptions, setCityOptions] = useState([]);
  const [formOptions, setFormOptions] = useState([]);
  const [degreeOptions, setDegreeOptions] = useState([]);
  const [cityInput, setCityInput] = useState('');
  const [subjects, setSubjects] = useState([]);

  useEffect(() => {
    const fetchProfileData = async () => {
      try {
        const response = await authFetch('/profile');

        if (response.status === 404) {
          setProfileData(createEmptyProfile());
          return;
        }

        if (!response.ok) {
          return;
        }

        const data = await response.json();
        setProfileData({
          hasMedal: data.hasMedal ?? false,
          needDormitory: data.needDormitory ?? false,
          needMtc: data.needMtc ?? false,
          needState: data.needState ?? false,
          needFree: data.needFree ?? false,
          maxBudget: data.maxBudget ?? 0,
          educationTypes: data.educationTypes?.map(type => ({ id: type, name: type })) || [],
          educationDegrees: data.educationDegrees?.map(degree => ({ id: degree, name: degree })) || [],
          exams: data.exams?.map(exam => ({ key: exam.key, value: exam.value?.toString() ?? '' })) || [],
          cities: data.cities || [],
          educationRoutes: data.educationRoutes || []
        });
      } finally {
      }
    };

    const fetchSubjects = async () => {
      try {
        const response = await authFetch('/inp/subjects');
        if (response.ok) {
          const data = await response.json();
          setSubjects(data);
        }
      } finally {
      }
    };

    fetchProfileData();
    fetchSubjects();
  }, [authFetch]);

  const loadOptionsData = async () => {
    try {
      const [routesRes, typesRes, degreesRes] = await Promise.all([
        authFetch('/inp/routes'),
        authFetch('/inp/types'),
        authFetch('/inp/degrees')
      ]);

      if (routesRes.ok) setRouteOptions(await routesRes.json());
      if (typesRes.ok) setFormOptions((await typesRes.json()).map(type => ({ id: type, name: type })));
      if (degreesRes.ok) setDegreeOptions((await degreesRes.json()).map(degree => ({ id: degree, name: degree })));

      setProfileData(prev => {
        const copy = deepCopy(prev);
        copy.educationRoutes = copy.educationRoutes.map(sel => {
          const match = routeOptions.find(opt => opt.name === sel.name);
          return match || sel;
        });
        copy.cities = copy.cities.map(sel => {
          const match = cityOptions.find(opt => opt.name === sel.name);
          return match || sel;
        });
        return copy;
      });
    } finally {
    }
  };

  const handleEditClick = async () => {
    try {
      await loadOptionsData();
      setIsEditing(true);
    } catch {
    }
  };

  const loadCities = async (firstLetter) => {
    try {
      if (!firstLetter) return;
      const res = await authFetch(`/inp/cities/${encodeURIComponent(firstLetter)}`);
      if (res.ok) {
        const cities = await res.json();
        setCityOptions(cities);
      }
    } catch {
      setCityOptions([]);
    }
  };

  const handleCityInputChange = (e) => {
    const value = e.target.value;
    setCityInput(value);
    if (value.length === 1) {
      loadCities(value[0]);
    } else if (value.length === 0) {
      setCityOptions([]);
    }
  };

  const handleSelectChange = (selectedOption, field) => {
    try {
      setProfileData(prev => {
        const newData = deepCopy(prev);
        const isAlreadyAdded = newData[field].some(item =>
          typeof item === 'object' ? item.id === selectedOption.id : item === selectedOption
        );
        if (!isAlreadyAdded) {
          newData[field] = [...newData[field], selectedOption];
        }
        return newData;
      });
    } catch {
    }
  };

  const removeSelectedItem = (item, field) => {
    setProfileData(prev => {
      const newData = deepCopy(prev);
      newData[field] = newData[field].filter(i => {
        if (typeof item === 'string') return i !== item;
        return i.id !== item.id;
      });
      return newData;
    });
  };

  const handleInputChange = (e, field, subField = null, index = null) => {
    let value = e.target.type === 'checkbox' ? e.target.checked : e.target.value;

    if (field === 'exams' && subField === 'value') {
      value = validateExamScore(value);
    }

    if (field === "maxBudget") {
      value = validateMaxBudget(value)
    }

    setProfileData(prev => {
      const newData = deepCopy(prev);
      if (subField && index !== null) {
        newData[field][index][subField] = value;
      } else {
        newData[field] = value;
      }
      return newData;
    });
  };

  const handleScoreChange = (e, subject) => {
    const value = validateExamScore(e.target.value);
    const existingExamIndex = profileData.exams.findIndex(exam => exam.key === subject);

    if (existingExamIndex >= 0) {
      handleInputChange(
        { target: { value } },
        'exams',
        'value',
        existingExamIndex
      );
    } else if (value !== '') {
      const newExams = [...profileData.exams, { key: subject, value }];
      handleInputChange(
        { target: { value: newExams } },
        'exams'
      );
    }
  };

  const prepareRequestData = async () => {
    const formattedExams = (profileData.exams || []).map(exam => ({
      key: exam.key,
      value: exam.value ? parseInt(exam.value) : 0
    }));

    const cityIds = await Promise.all(
      (profileData.cities || []).map(async city => {
        if (city && typeof city === 'object') {
          return city.id;
        }
        const firstLetter = city[0];
        const res = await authFetch(`/inp/cities/${encodeURIComponent(firstLetter)}`);
        if (!res.ok) return null;
        const list = await res.json();
        const match = list.find(c => c.name === city);
        return match?.id ?? null;
      })
    );

    const educationRouteIds = (profileData.educationRoutes || []).map(route => {
      if (route && typeof route === 'object') return route.id;
      const match = routeOptions.find(r => r.name === route);
      return match?.id ?? null;
    });

    return {
      hasMedal: profileData.hasMedal,
      needDormitory: profileData.needDormitory,
      needMtc: profileData.needMtc,
      needState: profileData.needState,
      needFree: profileData.needFree,
      maxBudget: profileData.needFree
        ? 0
        : (parseInt(profileData.maxBudget, 10) || 0),
      educationTypes: profileData.educationTypes.map(i => i.name),
      educationDegrees: profileData.educationDegrees.map(i => i.name),
      exams: formattedExams,
      cityIds: cityIds.filter(id => id !== null),
      educationRouteIds: educationRouteIds.filter(id => id !== null),
    };
  };

  const handleSave = async () => {
    try {
      if (routeOptions.length === 0 || cityOptions.length === 0) {
        await loadOptionsData();
      }

      const requestData = await prepareRequestData();

      let response = await authFetch('/profile', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(requestData)
        });

      if (response.status === 409) {
        response = await authFetch('/profile', {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(requestData)
      });
      }

      if (response.ok) {
        alert('Профиль сохранён');
        setCityInput('');
        setIsEditing(false);
      } else {
        alert('Профиль НЕ сохранён');
      }
    } catch {
      alert('Профиль НЕ сохранён');
    }
  };

  return (
    <div className="profile-container">
      <h1>Профиль</h1>

      <div className="form-group">
        <h3>Баллы ЕГЭ</h3>
        {subjects.map((subject) => {
          const exam = profileData.exams.find(e => e.key === subject);
          const score = exam ? exam.value : '';

          return (
            <div key={subject} className="ege-score">
              <span>{subject}:</span>
              {isEditing ? (
                <input
                  type="number"
                  min="1"
                  max="100"
                  value={score}
                  onChange={(e) => handleScoreChange(e, subject)}
                  placeholder=""
                  className="ege-input"
                />
              ) : (
                <div className="view-mode-field ege-score-view">
                  {score || ''}
                </div>
              )}
            </div>
          );
        })}
      </div>

      <div className="form-group checkbox-group">
        <label className="checkbox-item">
          <input
            type="checkbox"
            checked={profileData.hasMedal}
            onChange={(e) => handleInputChange(e, 'hasMedal')}
            disabled={!isEditing}
            className={!isEditing ? 'disabled-checkbox' : ''}
          />
          <span className="checkbox-label">Наличие золотой медали</span>
        </label>
      </div>

      <div className="form-group">
        <h3>Специальность</h3>
        <MultiSelect
          options={routeOptions}
          field="educationRoutes"
          placeholder="Выберите специальность"
          disabled={!isEditing}
          selectedItems={profileData.educationRoutes}
          onSelectChange={handleSelectChange}
          onRemoveItem={removeSelectedItem}
        />
      </div>

      <div className="form-group">
        <h3>Город</h3>
        <MultiSelect
          options={cityOptions}
          field="cities"
          placeholder="Выберите город"
          disabled={!isEditing}
          isCity={true}
          cityInput={cityInput}
          onCityInputChange={handleCityInputChange}
          selectedItems={profileData.cities}
          onSelectChange={handleSelectChange}
          onRemoveItem={removeSelectedItem}
        />
      </div>

      <div className="form-group checkbox-group">
        <label className="checkbox-item">
          <input
            type="checkbox"
            checked={profileData.needFree || false}
            onChange={(e) => handleInputChange(e, 'needFree')}
            disabled={!isEditing}
            className={!isEditing ? 'disabled-checkbox' : ''}
          />
          <span className="checkbox-label">Только бюджет</span>
        </label>
      </div>

      {!profileData.needFree && (
        <div className="form-group">
          <h3>Максимальная сумма за семестр (руб.)</h3>
          {isEditing ? (
            <input
              type="number"
              value={profileData.maxBudget}
              onChange={(e) => handleInputChange(e, 'maxBudget')}
              min="0"
            />
          ) : (
            <div className="view-mode-field">{profileData.maxBudget}</div>
          )}
        </div>
      )}

      <div className="form-group">
        <h3>Форма обучения</h3>
        <MultiSelect
          options={formOptions}
          field="educationTypes"
          placeholder="Выберите форму обучения"
          disabled={!isEditing}
          selectedItems={profileData.educationTypes}
          onSelectChange={handleSelectChange}
          onRemoveItem={removeSelectedItem}
        />
      </div>

      <div className="form-group">
        <h3>Степень обучения</h3>
        <MultiSelect
          options={degreeOptions}
          field="educationDegrees"
          placeholder="Выберите степень"
          disabled={!isEditing}
          selectedItems={profileData.educationDegrees}
          onSelectChange={handleSelectChange}
          onRemoveItem={removeSelectedItem}
        />
      </div>

      <div className="checkbox-group">
        <div className="form-group checkbox-group">
          <label className="checkbox-item">
            <input
              type="checkbox"
              checked={profileData.needMtc || false}
              onChange={(e) => handleInputChange(e, 'needMtc')}
              disabled={!isEditing}
              className={!isEditing ? 'disabled-checkbox' : ''}
            />
            <span className="checkbox-label">Нужен ВУЦ</span>
          </label>
        </div>

        <div className="form-group checkbox-group">
          <label className="checkbox-item">
            <input
              type="checkbox"
              checked={profileData.needState || false}
              onChange={(e) => handleInputChange(e, 'needState')}
              disabled={!isEditing}
              className={!isEditing ? 'disabled-checkbox' : ''}
            />
            <span className="checkbox-label">Нужен государственный ВУЗ</span>
          </label>
        </div>

        <div className="form-group checkbox-group">
          <label className="checkbox-item">
            <input
              type="checkbox"
              checked={profileData.needDormitory || false}
              onChange={(e) => handleInputChange(e, 'needDormitory')}
              disabled={!isEditing}
              className={!isEditing ? 'disabled-checkbox' : ''}
            />
            <span className="checkbox-label">Нужно общежитие</span>
          </label>
        </div>
      </div>

      <div className="profile-actions">
        {!isEditing ? (
          <button onClick={handleEditClick} className="save-button">
            Изменить
          </button>
        ) : (
          <button onClick={handleSave} className="save-button">
            Сохранить
          </button>
        )}
      </div>
    </div>
  );
}
