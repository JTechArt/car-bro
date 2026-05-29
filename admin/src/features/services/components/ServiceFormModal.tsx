import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { createService } from '../api/serviceApi';
import { useToast } from '@/hooks/useToast';
import { Modal } from '@/components/ui/Modal';
import { Button } from '@/components/ui/Button';

const schema = z.object({
  name: z.string().min(1, 'Name is required'),
  description: z.string().optional(),
  type: z.enum(['FIXED', 'TIER', 'ADDON'] as const),
  price: z.number({ invalid_type_error: 'Price must be a number' }).positive('Price must be positive'),
  durationMinutes: z.number({ invalid_type_error: 'Duration must be a number' }).positive('Duration must be positive'),
  displayOrder: z.number().default(0),
  active: z.boolean().default(true),
});

type FormValues = z.infer<typeof schema>;

interface ServiceFormModalProps {
  open: boolean;
  onClose: () => void;
}

export function ServiceFormModal({ open, onClose }: ServiceFormModalProps) {
  const qc = useQueryClient();
  const toast = useToast();
  const { register, handleSubmit, formState: { errors }, reset } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { type: 'FIXED', displayOrder: 0, active: true },
  });

  const { mutate, isPending } = useMutation({
    mutationFn: createService,
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['services'] });
      toast.success('Service created');
      reset();
      onClose();
    },
    onError: () => toast.error('Failed to create service'),
  });

  return (
    <Modal open={open} onClose={onClose} title="Create Service">
      <form
        onSubmit={handleSubmit(v => mutate({
          name: v.name,
          description: v.description,
          type: v.type,
          price: v.price,
          durationMinutes: v.durationMinutes,
          displayOrder: v.displayOrder,
          active: v.active,
        }))}
        className="space-y-4"
      >
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Name *</label>
          <input {...register('name')} className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm" />
          {errors.name && <p className="text-xs text-red-600 mt-1">{errors.name.message}</p>}
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Type</label>
          <select {...register('type')} className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm">
            <option value="FIXED">Fixed</option>
            <option value="TIER">Tier</option>
            <option value="ADDON">Add-on</option>
          </select>
        </div>
        <div className="grid grid-cols-2 gap-3">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Price (AMD) *</label>
            <input type="number" {...register('price', { valueAsNumber: true })} className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm" />
            {errors.price && <p className="text-xs text-red-600 mt-1">{errors.price.message}</p>}
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Duration (min) *</label>
            <input type="number" {...register('durationMinutes', { valueAsNumber: true })} className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm" />
            {errors.durationMinutes && <p className="text-xs text-red-600 mt-1">{errors.durationMinutes.message}</p>}
          </div>
        </div>
        <div className="flex justify-end gap-3 pt-2">
          <Button variant="secondary" type="button" onClick={onClose}>Cancel</Button>
          <Button type="submit" loading={isPending}>Create Service</Button>
        </div>
      </form>
    </Modal>
  );
}
