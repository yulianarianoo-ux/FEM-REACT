import Swal from 'sweetalert2';

export async function confirmarAccion({
  title = '¿Estás seguro?',
  text = '',
  confirmText = 'Sí, confirmar',
  cancelText = 'Cancelar',
  icon = 'question',
  danger = false,
}) {

  const result = await Swal.fire({
    title,
    text,
    icon,
    showCancelButton: true,

    confirmButtonColor: danger ? '#e11d48' : '#059669',
    cancelButtonColor: '#334155',
    confirmButtonText: confirmText,
    cancelButtonText: cancelText,
    reverseButtons: true,
  });
  return result.isConfirmed;
}

export function mostrarExito(title, text = '') {
  return Swal.fire({
    icon: 'success',
    title,
    text,
    confirmButtonColor: '#059669',
    timer: 3200,
    timerProgressBar: true,
  });
}

export function mostrarError(title, text = '') {
  return Swal.fire({
    icon: 'error',
    title,
    text,
    confirmButtonColor: '#0f172a',
  });
}
