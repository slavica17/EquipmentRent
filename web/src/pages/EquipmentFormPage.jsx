import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { equipmentApi } from '../api/equipmentApi'
import EquipmentForm from './EquipmentForm'

const EMPTY_VALUES = {
  name: '',
  type: '',
  description: '',
  price: '',
  status: 'AVAILABLE',
  photo: null,
}

/** Pretvara opremu sa servera u početne vrednosti forme. */
function toFormValues(item) {
  return {
    name: item.name,
    type: item.type,
    description: item.description,
    price: String(item.pricePerHour),
    status: item.status,
    photo: { path: item.photoUrl.replace(/^\/files\//, ''), url: item.photoUrl },
  }
}

export default function EquipmentFormPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const isEdit = id !== undefined

  const [state, setState] = useState({ status: isEdit ? 'loading' : 'ready', item: null, error: '' })

  useEffect(() => {
    if (!isEdit) return
    let cancelled = false
    equipmentApi.get(id)
      .then((item) => {
        if (!cancelled) setState({ status: 'ready', item, error: '' })
      })
      .catch((err) => {
        if (!cancelled) setState({ status: 'error', item: null, error: err.message })
      })
    return () => {
      cancelled = true
    }
  }, [id, isEdit])

  if (state.status === 'loading') return <p>Učitavanje...</p>

  if (state.status === 'error') {
    return (
      <>
        <p>{state.error}</p>
        <button className="btn btn-outline" onClick={() => navigate('/oprema')}>
          Nazad na listu
        </button>
      </>
    )
  }

  return (
    <EquipmentForm
      title={isEdit ? 'Izmena opreme' : 'Dodavanje opreme'}
      initial={isEdit ? toFormValues(state.item) : EMPTY_VALUES}
      onSubmit={isEdit ? (data) => equipmentApi.update(id, data) : equipmentApi.create}
    />
  )
}