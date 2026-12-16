import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { ArrowLeft, ImagePlus } from 'lucide-react'
import { equipmentApi } from '../api/equipmentApi'
import FormField from '../components/ui/FormField'
import './EquipmentFormPage.css'

const STATUS_OPTIONS = [
  { value: 'AVAILABLE', label: 'Dostupna' },
  { value: 'MAINTENANCE', label: 'Na održavanju' },
  { value: 'DISABLED', label: 'Isključena iz sistema' },
]

export default function EquipmentForm({ title, initial, onSubmit }) {
  const navigate = useNavigate()

  const [types, setTypes] = useState([])
  const [name, setName] = useState(initial.name)
  const [type, setType] = useState(initial.type)
  const [description, setDescription] = useState(initial.description)
  const [price, setPrice] = useState(initial.price)
  const [status, setStatus] = useState(initial.status)
  const [photo, setPhoto] = useState(initial.photo) // { path, url } ili null

  const [errors, setErrors] = useState({})
  const [formError, setFormError] = useState('')
  const [uploading, setUploading] = useState(false)
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    equipmentApi.types()
      .then(setTypes)
      .catch(() => setFormError('Tipovi opreme se ne mogu učitati.'))
  }, [])

  async function handlePhotoChange(e) {
    const file = e.target.files[0]
    e.target.value = ''
    if (!file) return

    setUploading(true)
    setErrors((prev) => ({ ...prev, photo: undefined }))
    try {
      setPhoto(await equipmentApi.uploadPhoto(file))
    } catch (err) {
      setErrors((prev) => ({ ...prev, photo: err.message }))
    } finally {
      setUploading(false)
    }
  }

  function validate() {
    const found = {}
    if (!name.trim()) found.name = 'Unesite naziv opreme.'
    if (!type) found.type = 'Izaberite tip opreme.'
    if (!description.trim()) found.description = 'Unesite opis opreme.'
    if (!(Number(price.replace(',', '.')) > 0)) found.price = 'Unesite cenu veću od nule.'
    if (!photo) found.photo = 'Dodajte fotografiju opreme.'
    return found
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setFormError('')

    const found = validate()
    setErrors(found)
    if (Object.keys(found).length > 0) return

    setSubmitting(true)
    try {
      await onSubmit({
        name: name.trim(),
        type,
        description: description.trim(),
        pricePerHour: Number(price.replace(',', '.')),
        photo: photo.path,
        status,
      })
      navigate('/oprema')
    } catch (err) {
      setFormError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  const fieldClass = (key) => `field ${errors[key] ? 'field--error' : ''}`

  return (
    <>
      <div className="form-header">
        <button type="button" className="back-button" onClick={() => navigate('/oprema')} aria-label="Nazad">
          <ArrowLeft size={28} />
        </button>
        <h1>{title}</h1>
      </div>

      <form className="form-grid" onSubmit={handleSubmit} noValidate>
        <FormField label="Naziv opreme" required error={errors.name}>
          <input
            className={fieldClass('name')}
            placeholder="Unesite naziv opreme"
            value={name}
            onChange={(e) => setName(e.target.value)}
          />
        </FormField>

        <FormField label="Tip opreme" required error={errors.type}>
          <select className={fieldClass('type')} value={type} onChange={(e) => setType(e.target.value)}>
            <option value="">Izaberite tip opreme</option>
            {types.map((t) => (
              <option key={t} value={t}>{t}</option>
            ))}
          </select>
        </FormField>

        <FormField label="Opis opreme" required error={errors.description} className="form-field--full">
          <textarea
            className={`${fieldClass('description')} field--textarea`}
            placeholder="Unesite kratak opis"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
          />
        </FormField>

        <FormField label="Cena po satu (RSD)" required error={errors.price}>
          <input
            className={fieldClass('price')}
            inputMode="decimal"
            placeholder="npr. 500"
            value={price}
            onChange={(e) => setPrice(e.target.value)}
          />
        </FormField>

        <FormField label="Status opreme" required>
          <select className="field" value={status} onChange={(e) => setStatus(e.target.value)}>
            {STATUS_OPTIONS.map((option) => (
              <option key={option.value} value={option.value}>{option.label}</option>
            ))}
          </select>
        </FormField>

        <FormField label="Fotografija opreme" required error={errors.photo} className="form-field--full">
          <span className={`photo-box ${photo ? 'photo-box--filled' : ''} ${errors.photo ? 'photo-box--error' : ''}`}>
            {photo ? <img src={photo.url} alt="Pregled fotografije" /> : <ImagePlus size={44} />}
            {uploading && <span className="photo-note">Otpremanje...</span>}
          </span>
          <input
            type="file"
            accept="image/jpeg,image/png,image/webp"
            hidden
            onChange={handlePhotoChange}
          />
        </FormField>

        {formError && <p className="form-banner" role="alert">{formError}</p>}

        <div className="form-actions">
          <button type="button" className="btn btn-outline" onClick={() => navigate('/oprema')}>
            Otkaži
          </button>
          <button type="submit" className="btn btn-primary" disabled={submitting || uploading}>
            Sačuvaj
          </button>
        </div>
      </form>
    </>
  )
}